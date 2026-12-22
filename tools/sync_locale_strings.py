import pathlib
import xml.etree.ElementTree as ET

root = pathlib.Path(__file__).resolve().parents[1] / "app" / "src" / "main" / "res"
english = ET.parse(root / "values" / "strings.xml").getroot()
key_values = {item.attrib["name"]: (item.text or "", item.attrib.get("translatable", "true")) for item in english}

folders = {
    "as": "values-as",
    "bn": "values-bn",
    "brx": "values-b+brx",
    "doi": "values-b+doi",
    "gu": "values-gu",
    "hi": "values-hi",
    "kn": "values-kn",
    "ks": "values-ks",
    "kok": "values-b+kok",
    "mai": "values-b+mai",
    "ml": "values-ml",
    "mni": "values-b+mni",
    "mr": "values-mr",
    "ne": "values-ne",
    "or": "values-or",
    "pa": "values-pa",
    "sa": "values-sa",
    "sat": "values-b+sat",
    "sd": "values-sd",
    "ta": "values-ta",
    "te": "values-te",
    "ur": "values-ur",
}

for locale, folder_name in folders.items():
    folder = root / folder_name
    folder.mkdir(parents=True, exist_ok=True)
    target_file = folder / "strings.xml"
    existing = {}
    if target_file.exists():
        for item in ET.parse(target_file).getroot():
            existing[item.attrib["name"]] = item

    lines = ["<resources>"]
    for key, (value, translatable) in key_values.items():
        if key in existing:
            value = existing[key].text or ""
        attr = ' translatable="false"' if translatable == "false" else ""
        lines.append(f'    <string name="{key}"{attr}>{value}</string>')
    lines.append("</resources>")
    target_file.write_text("\n".join(lines) + "\n", encoding="utf-8")
