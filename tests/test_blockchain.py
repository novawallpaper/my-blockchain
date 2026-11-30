import unittest

from blockchain import Blockchain


class BlockchainTests(unittest.TestCase):
    def setUp(self):
        self.coin = Blockchain(difficulty=2)

    def test_genesis_chain_is_valid(self):
        self.assertEqual(len(self.coin.chain), 1)
        self.assertTrue(self.coin.is_valid())

    def test_transaction_is_in_mined_block(self):
        self.coin.add_transaction("alice", "bob", 3)
        block = self.coin.mine_pending_transactions("miner")
        self.assertEqual(block.transactions[0]["recipient"], "bob")
        self.assertEqual(block.transactions[-1]["sender"], "NETWORK")
        self.assertEqual(self.coin.pending_transactions, [])
        self.assertTrue(self.coin.is_valid())

    def test_tampering_is_detected(self):
        self.coin.add_transaction("alice", "bob", 3)
        self.coin.mine_pending_transactions("miner")
        self.coin.chain[1].transactions[0]["amount"] = 999
        self.assertFalse(self.coin.is_valid())

    def test_invalid_amount_is_rejected(self):
        with self.assertRaises(ValueError):
            self.coin.add_transaction("alice", "bob", 0)


if __name__ == "__main__":
    unittest.main()
