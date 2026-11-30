import tempfile
import unittest
from pathlib import Path

from wallet import create_wallet, save_encrypted_private_key, sign_transaction, verify_transaction


class WalletTests(unittest.TestCase):
    def test_signature_verifies(self):
        private_key, address = create_wallet()
        transaction = {"sender": address, "recipient": "TWrecipient", "amount": 2.5}
        signature = sign_transaction(private_key, transaction)
        self.assertTrue(verify_transaction(private_key.public_key(), transaction, signature))

    def test_modified_transaction_is_rejected(self):
        private_key, address = create_wallet()
        transaction = {"sender": address, "recipient": "TWrecipient", "amount": 2.5}
        signature = sign_transaction(private_key, transaction)
        changed = {"sender": address, "recipient": "TWrecipient", "amount": 2500}
        self.assertFalse(verify_transaction(private_key.public_key(), changed, signature))

    def test_wrong_key_is_rejected(self):
        private_key, address = create_wallet()
        other_key, _ = create_wallet()
        transaction = {"sender": address, "recipient": "TWrecipient", "amount": 1}
        signature = sign_transaction(private_key, transaction)
        self.assertFalse(verify_transaction(other_key.public_key(), transaction, signature))

    def test_private_key_is_encrypted_and_not_overwritten(self):
        private_key, _ = create_wallet()
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / "wallet.pem"
            save_encrypted_private_key(private_key, path, "a-very-strong-password")
            self.assertIn(b"ENCRYPTED", path.read_bytes())
            with self.assertRaises(FileExistsError):
                save_encrypted_private_key(private_key, path, "another-strong-password")


if __name__ == "__main__":
    unittest.main()
