# My Blockchain

A first educational proof-of-work blockchain prototype. The coin name and ticker are intentionally left undecided.

## Run it from a phone

1. Open this repository on GitHub.
2. Use GitHub Codespaces (if enabled for your account) and create a codespace on the `main` branch.
3. In the terminal, run:

```bash
python blockchain.py
```

Run the tests:

```bash
python -m unittest discover -s tests -v
```

## What is included

- SHA-256 block hashing
- Proof-of-work mining
- Previous-block hash linking
- A basic pending transaction list
- A simple mining reward
- Chain integrity checks
- Unit tests

## Important limitations

This is a learning prototype that runs as one local program. It is **not** Bitcoin and is not yet an independent decentralized cryptocurrency. It does not include peer-to-peer node discovery, network consensus, secure wallets/private-key signing, transaction signatures, balances/UTXO validation, difficulty adjustment, spam protection, audited cryptography, or production monitoring. The current example does not enforce spendable balances, so do not use it for real funds.

A real public blockchain needs multiple independently operated nodes, a carefully specified consensus protocol, security review, reliable infrastructure, and legal/compliance review before any public launch or fundraising.
