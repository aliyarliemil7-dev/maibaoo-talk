#!/usr/bin/env python3
"""Convert Meta NLLB-200 Distilled 600M to INT8 CTranslate2 format.

Usage:
    pip install ctranslate2 transformers sentencepiece torch
    python scripts/convert_nllb_int8.py --output ./models_out/nllb-200-600m-int8
"""
import argparse
import subprocess
import sys

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--model", default="facebook/nllb-200-distilled-600M")
    parser.add_argument("--output", default="./models_out/nllb-200-600m-int8")
    parser.add_argument("--quantization", default="int8")
    args = parser.parse_args()

    cmd = [
        "ct2-transformers-converter",
        "--model", args.model,
        "--quantization", args.quantization,
        "--output_dir", args.output,
        "--force",
    ]
    print("Running:", " ".join(cmd))
    subprocess.run(cmd, check=True)
    print(f"Done! INT8 CTranslate2 model saved to: {args.output}")
    print("Note: Check CC BY-NC 4.0 license terms before commercial distribution.")

if __name__ == "__main__":
    main()
