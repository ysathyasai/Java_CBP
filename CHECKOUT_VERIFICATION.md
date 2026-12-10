# Verify the YieldGrid checkout

YieldGrid is a Java Swing and MySQL course project. This guide traces one checkout across two farmers and shows what the automated tests actually prove.

## Follow the checkout

1. [OrderService](src/yieldgrid/service/OrderService.java#L120-L177) checks the cart against the available stock and groups the items by farmer.
2. [OrderDAO](src/yieldgrid/dao/OrderDAO.java#L35-L108) writes the farmer orders, line items, and stock deductions on one JDBC connection. The conditional stock write uses the quantity available at write time; the earlier stock read alone is not enough.
3. The DAO commits all of those writes together. The service clears the cart only after a successful checkout; on failure, the cart can be reviewed and retried.

## Read the two-farmer fixture

The [rollback and retry test](src/yieldgrid/test/WorkflowVerificationTest.java#L1048-L1092) uses synthetic crops. Each farmer starts with five units, and the buyer requests two from each.

| Stage | First farmer's stock | Second farmer's stock | New orders | Cart |
| --- | ---: | ---: | ---: | --- |
| Cart is prepared | 5 | 5 | 0 | Two crop entries |
| Fixture changes the second crop after precheck | 5 | 1 | 0 | Two crop entries |
| Checkout fails and rolls back | 5 | 1 | 0 | Both entries kept |
| Fixture restores the second crop to five, then retries | 3 | 3 | 2, one per farmer | Empty after commit |

The second farmer's change is separate from checkout, so it is not rolled back. This is one controlled ordering of reads and writes, not a load test or a claim about every concurrency scenario. The same fixture also checks partial sales, sold-out listings, and manually hidden listings.

## Run or inspect the checks

- Start with the [offline commands in the README](README.md#-testing--verification). On Linux or macOS, `sh verify-offline.sh` uses a temporary build directory and does not use JDBC or MySQL. The README also has the Windows PowerShell command.
- The [GitHub Actions workflow](.github/workflows/workflow-verification.yml) runs the Java 17 offline checks on Linux and Windows. Its separate Ubuntu database job starts a fresh, digest-pinned MySQL 8.4 container with a loopback-only port, a temporary data directory, and generated test credentials. It verifies the JDBC artifact's checksum and checks the rollback and retry assertions in the live fixture.
- For a manual database run, follow the [test-only configuration instructions](README.md#-testing--verification). Use a new disposable server and schema, not a same-named schema on an existing server. The suite initializes demo tables and changes synthetic stock and accounts.

These checks do not certify a production deployment, validate a desktop screen reader, or test checkout against real customer data.
