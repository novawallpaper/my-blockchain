"""Educational proof-of-work blockchain prototype.

This is a local learning project, not production cryptocurrency software.
It has no peer-to-peer networking, wallet security, or audited consensus.
"""
from __future__ import annotations

import hashlib
import json
import time
from dataclasses import asdict, dataclass, field
from typing import Any


def stable_hash(data: Any) -> str:
    encoded = json.dumps(data, sort_keys=True, separators=(",", ":")).encode()
    return hashlib.sha256(encoded).hexdigest()


@dataclass
class Block:
    index: int
    timestamp: float
    transactions: list[dict[str, Any]]
    previous_hash: str
    nonce: int = 0
    hash: str = ""

    def header(self) -> dict[str, Any]:
        return {
            "index": self.index,
            "timestamp": self.timestamp,
            "transactions": self.transactions,
            "previous_hash": self.previous_hash,
            "nonce": self.nonce,
        }

    def calculate_hash(self) -> str:
        return stable_hash(self.header())

    def mine(self, difficulty: int) -> None:
        target = "0" * difficulty
        while True:
            self.hash = self.calculate_hash()
            if self.hash.startswith(target):
                return
            self.nonce += 1


@dataclass
class Blockchain:
    difficulty: int = 3
    mining_reward: float = 10.0
    chain: list[Block] = field(default_factory=list)
    pending_transactions: list[dict[str, Any]] = field(default_factory=list)

    def __post_init__(self) -> None:
        if not self.chain:
            genesis = Block(0, time.time(), [], "0" * 64)
            genesis.mine(self.difficulty)
            self.chain.append(genesis)

    @property
    def latest_block(self) -> Block:
        return self.chain[-1]

    def add_transaction(self, sender: str, recipient: str, amount: float) -> None:
        if not sender.strip() or not recipient.strip():
            raise ValueError("Sender and recipient are required.")
        if not isinstance(amount, (int, float)) or amount <= 0:
            raise ValueError("Amount must be a positive number.")
        self.pending_transactions.append({
            "sender": sender.strip(),
            "recipient": recipient.strip(),
            "amount": float(amount),
        })

    def mine_pending_transactions(self, miner_address: str) -> Block:
        if not miner_address.strip():
            raise ValueError("Miner address is required.")
        reward_tx = {
            "sender": "NETWORK",
            "recipient": miner_address.strip(),
            "amount": self.mining_reward,
        }
        block = Block(
            index=len(self.chain),
            timestamp=time.time(),
            transactions=self.pending_transactions + [reward_tx],
            previous_hash=self.latest_block.hash,
        )
        block.mine(self.difficulty)
        self.chain.append(block)
        self.pending_transactions = []
        return block

    def is_valid(self) -> bool:
        if not self.chain:
            return False
        for i, block in enumerate(self.chain):
            if block.hash != block.calculate_hash():
                return False
            if not block.hash.startswith("0" * self.difficulty):
                return False
            if i == 0:
                if block.previous_hash != "0" * 64:
                    return False
            else:
                previous = self.chain[i - 1]
                if block.previous_hash != previous.hash:
                    return False
                if block.index != previous.index + 1:
                    return False
        return True

    def to_dict(self) -> dict[str, Any]:
        return {
            "difficulty": self.difficulty,
            "mining_reward": self.mining_reward,
            "chain": [asdict(block) for block in self.chain],
            "pending_transactions": self.pending_transactions,
        }


if __name__ == "__main__":
    coin = Blockchain()
    coin.add_transaction("alice", "bob", 2.5)
    mined = coin.mine_pending_transactions("miner-1")
    print(json.dumps(coin.to_dict(), indent=2))
    print(f"\nMined block: {mined.hash}")
    print(f"Chain valid: {coin.is_valid()}")
