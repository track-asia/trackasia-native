import argparse
import base64
import hashlib
import json
from pathlib import Path
import struct
import subprocess
import unittest
import xml.etree.ElementTree as ElementTree
from zipfile import ZipFile


ROOT = Path(__file__).resolve().parents[1]
ANDROID_RES = ROOT / "platform/android/TrackAsiaAndroid/src/main/res"
DENSITIES = {"mdpi": 21, "hdpi": 32, "xhdpi": 42, "xxhdpi": 63, "xxxhdpi": 84}


def png_size(content):
    if content[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError("Logo is not a PNG")
    return struct.unpack(">II", content[16:24])


class LogoAssetsTest(unittest.TestCase):
    def test_android_density_sizes(self):
        for density, size in DENSITIES.items():
            with self.subTest(density=density):
                content = (ANDROID_RES / f"drawable-{density}/trackasia_logo_icon.png").read_bytes()
                self.assertEqual(png_size(content), (size, size))

    def test_android_copies_match(self):
        sibling = ROOT.parent / "trackasia-maps-android"
        if not sibling.is_dir():
            self.skipTest("Optional sibling SDK checkout is not available")
        for module in ["sdk", "plugin-logo"]:
            for density in DENSITIES:
                with self.subTest(module=module, density=density):
                    relative = f"drawable-{density}/trackasia_logo_icon.png"
                    self.assertEqual(
                        (ANDROID_RES / relative).read_bytes(),
                        (sibling / module / "src/main/res" / relative).read_bytes(),
                    )

    def test_ios_scale_and_embedded_pixels(self):
        resources = ROOT / "platform/ios/resources/Images.xcassets"
        for imageset in ["trackasia-logo-icon", "trackasia-logo-stroke-gray"]:
            directory = resources / f"{imageset}.imageset"
            manifest = json.loads((directory / "Contents.json").read_text())
            self.assertEqual({image["scale"] for image in manifest["images"]}, {"1x", "2x", "3x"})
            for image in manifest["images"]:
                with self.subTest(imageset=imageset, scale=image["scale"]):
                    size = 21 * int(image["scale"][0])
                    svg = ElementTree.parse(directory / image["filename"]).getroot()
                    self.assertEqual(float(svg.attrib["width"]), 21)
                    self.assertEqual(float(svg.attrib["height"]), 21)
                    embedded = svg.find("{http://www.w3.org/2000/svg}image")
                    content = base64.b64decode(embedded.attrib["href"].split(",", 1)[1])
                    self.assertEqual(png_size(content), (size, size))
                    density = {21: "mdpi", 42: "xhdpi", 63: "xxhdpi"}[size]
                    self.assertEqual(
                        content,
                        (ANDROID_RES / f"drawable-{density}/trackasia_logo_icon.png").read_bytes(),
                    )


def check_archive(filename):
    with ZipFile(filename) as archive:
        logos = [name for name in archive.namelist() if name.endswith("/trackasia_logo_icon.png")]
        if len(logos) != len(DENSITIES):
            raise AssertionError(f"Expected five density resources, found {logos}")
        for name in logos:
            density = next(density for density in DENSITIES if f"drawable-{density}" in name)
            expected = DENSITIES[density]
            content = archive.read(name)
            actual = png_size(content)
            if actual != (expected, expected):
                raise AssertionError(f"{name}: {actual} != {(expected, expected)}")
            source = ANDROID_RES / f"drawable-{density}/trackasia_logo_icon.png"
            if filename.suffix.lower() == ".aar" and content != source.read_bytes():
                raise AssertionError(f"{name}: packaged logo differs from source")
            print(f"PASS {name}: {actual}, matches source size")
    digest = hashlib.sha256(Path(filename).read_bytes()).hexdigest()
    print(f"SHA256 {filename}: {digest}")


def check_catalog(filename):
    output = subprocess.check_output(["/usr/bin/assetutil", "--info", str(filename)], text=True)
    renditions = json.loads(output)
    for name in ["trackasia-logo-icon", "trackasia-logo-stroke-gray"]:
        images = [item for item in renditions if item.get("Name") == name and item.get("AssetType") == "Image"]
        if {item["Scale"] for item in images} != {1, 2, 3}:
            raise AssertionError(f"Missing compiled scales: {name}")
        for image in images:
            scale = image["Scale"]
            expected = 21 * scale
            if (image["PixelWidth"], image["PixelHeight"]) != (expected, expected):
                raise AssertionError(f"Incorrect compiled size: {image}")
            print(f"PASS {name} @{scale}x: {expected}px / {scale} = 21pt")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--aar", type=Path)
    parser.add_argument("--apk", type=Path)
    parser.add_argument("--car", type=Path)
    arguments = parser.parse_args()
    result = unittest.TextTestRunner(verbosity=2).run(
        unittest.defaultTestLoader.loadTestsFromTestCase(LogoAssetsTest)
    )
    if not result.wasSuccessful():
        raise SystemExit(1)
    for artifact in [arguments.aar, arguments.apk]:
        if artifact is not None:
            check_archive(artifact)
    if arguments.car is not None:
        check_catalog(arguments.car)
