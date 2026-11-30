"""Educational wallet prototype. Not audited or suitable for real funds."""
from __future__ import annotations

import argparse
import base64
import getpass
import hashlib
import json
import os
from pathlib import Path
from typing import Any

from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import ec
from cryptography.exceptions import InvalidSignature


def _public_key_bytes(public_key: ec.EllipticCurvePublicKey) -> bytes:
    numbers = public_key.public_numbers()
    return b"\x02" + numbers.x.to_bytes(32, "big") if numbers.y % 2 == 0 else b"\x03" + numbers.x.to_bytes(32, "big")


def wallet_address(public_key: ec.EllipticCurvePublicKey) -> str:
    """Return a prototype address (SHA-256 hex); not Bitcoin address encoding."""
    digest = hashlib.sha256(_public_key_bytes(public_key)).hexdigest()
    return "TW" + digest


def create_wallet() -> tuple[ec.EllipticCurvePrivateKey, str]:
    private_key = ec.generate_private_key(ec.SECP256K1())
    return private_key, wallet_address(private_key.public_key())


def transaction_message(transaction: dict[str, Any]) -> bytes:
    """Canonical JSON ensures the same transaction produces the same signed bytes."""
    return json.dumps(transaction, sort_keys=True, separators=(",", ":"), ensure_ascii=False).encode("utf-8")


def sign_transaction(private_key: ec.EllipticCurvePrivateKey, transaction: dict[str, Any]) -> str:
    signature = private_key.sign(transaction_message(transaction), ec.ECDSA(hashes.SHA256()))
    return base64.b64encode(signature).decode("ascii")


def verify_transaction(
    public_key: ec.EllipticCurvePublicKey,
    transaction: dict[str, Any],
    signature_b64: str,
) -> bool:
    try:
        signature = base64.b64decode(signature_b64, validate=True)
        public_key.verify(signature, transaction_message(transaction), ec.ECDSA(hashes.SHA256()))
        return True
    except (InvalidSignature, ValueError, TypeError):
        return False


def save_encrypted_private_key(private_key: ec.EllipticCurvePrivateKey, path: Path, password: str) -> None:
    if len(password) < 12:
        raise ValueError("Wallet password must be at least 12 characters.")
    if path.exists():
        raise FileExistsError(f"{path} already exists. Refusing to overwrite your wallet.")
    pem = private_key.private_bytes(
        encoding=serialization.Encoding.PEM,
        format=serialization.PrivateFormat.PKCS8,
        encryption_algorithm=serialization.BestAvailableEncryption(password.encode("utf-8")),
    )
    fd = os.open(path, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
    with os.fdopen(fd, "wb") as wallet_file:
        wallet_file.write(pem)


def main() -> None:
    parser = argparse.ArgumentParser(description="Create an educational TAZVIRA-chain prototype wallet.")
    parser.add_argument("command", choices=["create"])
    parser.add_argument("--file", default="wallet_private.pem", help="Local encrypted key file (never upload it).")
    args = parser.parse_args()

    password = getpass.getpass("Create a wallet password (minimum 12 characters): ")
    confirmation = getpass.getpass("Confirm password: ")
    if password != confirmation:
        raise SystemExit("Passwords do not match.")
    private_key, address = create_wallet()
    try:
        save_encrypted_private_key(private_key, Path(args.file), password)
    except (ValueError, FileExistsError) as error:
        raise SystemExit(str(error))
    print("Wallet created.")
    print(f"Address: {address}")
    print(f"Encrypted private key saved locally to: {args.file}")
    print("IMPORTANT: Back up this file securely. Never share it or upload it to GitHub.")


if __name__ == "__main__":
    main()
