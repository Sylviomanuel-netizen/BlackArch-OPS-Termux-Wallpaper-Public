import argparse
import hashlib
import json
import re
from pathlib import Path
from urllib.parse import unquote
from zipfile import ZipFile


ABI_FOR_ARCH = {
    "aarch64": "arm64-v8a",
    "arm": "armeabi-v7a",
    "i686": "x86",
    "x86_64": "x86_64",
}
STATUS_PATH = "var/lib/dpkg/status"
ROOT = Path(__file__).resolve().parents[2]


def read_packages(archive):
    status = archive.read(STATUS_PATH).decode("utf-8")
    packages = {}
    for paragraph in status.rstrip().split("\n\n"):
        fields = dict(line.split(": ", 1) for line in paragraph.splitlines()
                      if re.match(r"^[A-Za-z0-9-]+: ", line))
        name = fields.get("Package")
        if name is None:
            continue
        if name in packages:
            raise SystemExit(f"Duplicate package in bootstrap: {name}")
        packages[name] = {
            "version": fields["Version"],
            "source": fields.get("Source", name),
        }
    return packages


def read_bootstraps(pcre2_version):
    gradle = (ROOT / "app/build.gradle").read_text(encoding="utf-8")
    version, = re.findall(r'^\s*def version\s*=\s*"([^"]+)"', gradle, re.M)
    entries = re.findall(r'downloadBootstrap\("([^"]+)",\s*"([a-f0-9]{64})", version\)', gradle)
    if len(entries) != len(ABI_FOR_ARCH) or set(dict(entries)) != set(ABI_FOR_ARCH):
        raise SystemExit("Expected one pinned bootstrap for each of the four Android ABIs")

    bootstraps = {}
    for arch, expected_digest in entries:
        abi = ABI_FOR_ARCH[arch]
        path = ROOT / f"app/src/main/cpp/bootstrap-{arch}.zip"
        with path.open("rb") as stream:
            digest = hashlib.file_digest(stream, "sha256").hexdigest()
        if digest != expected_digest:
            raise SystemExit(f"{abi}: bootstrap SHA-256 does not match app/build.gradle")

        with ZipFile(path) as archive:
            bad_file = archive.testzip()
            if bad_file is not None:
                raise SystemExit(f"{abi}: corrupt bootstrap entry {bad_file}")
            packages = read_packages(archive)

        actual_version = packages.get("pcre2", {}).get("version")
        if actual_version != pcre2_version:
            raise SystemExit(f"{abi}: expected PCRE2 {pcre2_version}, found {actual_version}")

        bootstraps[abi] = (path, {"sha256": digest, "packages": packages})
    return "bootstrap-" + unquote(version), bootstraps


def verify_embedded(apk_path, bootstraps):
    with ZipFile(apk_path) as apk:
        expected_entries = {f"lib/{abi}/libtermux-bootstrap.so" for abi in bootstraps}
        found_entries = [name for name in apk.namelist() if name.endswith("/libtermux-bootstrap.so")]
        if len(found_entries) != len(expected_entries) or set(found_entries) != expected_entries:
            raise SystemExit("APK does not contain one bootstrap library for each Android ABI")
        for abi, (path, _) in bootstraps.items():
            library = apk.read(f"lib/{abi}/libtermux-bootstrap.so")
            if not library.startswith(b"\x7fELF") or path.read_bytes() not in library:
                raise SystemExit(f"{abi}: APK bootstrap does not contain the verified ZIP bytes")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--pcre2", required=True)
    parser.add_argument("--apk", type=Path)
    args = parser.parse_args()

    release, bootstraps = read_bootstraps(args.pcre2)
    result = {"bootstrap_release": release, "pcre2": args.pcre2,
              "abis": {abi: data for abi, (_, data) in bootstraps.items()}}
    if args.apk is not None:
        verify_embedded(args.apk, bootstraps)
        with args.apk.open("rb") as stream:
            result["apk_sha256"] = hashlib.file_digest(stream, "sha256").hexdigest()
    print(json.dumps(result, indent=2, sort_keys=True))


if __name__ == "__main__":
    main()
