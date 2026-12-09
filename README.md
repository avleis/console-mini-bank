# console-mini-bank

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)
![JDK](https://img.shields.io/badge/JDK-25-ED8B00?logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.8.0-02303A?logo=gradle&logoColor=white)
![JUnit 5](https://img.shields.io/badge/tests-JUnit%205-25A162?logo=junit5&logoColor=white)

A small bank that runs in the terminal. You open checking, savings and credit accounts, deposit and withdraw money, transfer it between accounts and check each account's history, all from a numbered menu.

I built it while learning Kotlin. Most of the work went into exact money arithmetic and into handling bad input without crashing.

## Quick start

You need Git and JDK 17 or newer. The project compiles with JDK 25; if you don't have it, Gradle downloads it during the first build.

```bash
git clone https://github.com/avleis/console-mini-bank.git
cd console-mini-bank
./gradlew -q --console=plain run
```

On Windows, run `.\gradlew.bat -q --console=plain run`. The two flags keep Gradle's progress bar and build messages out of the menu. The first start takes longer because Gradle downloads itself and the dependencies.

You can also open the project in IntelliJ IDEA and run `main()` in `src/main/kotlin/org/example/Main.kt`.

## Using the menu

| # | Menu item | You enter | Result |
|---|---|---|---|
| 1 | Open account | account type, owner's name | a new account with the next free number: `ACC-1`, `ACC-2`, … |
| 2 | Deposit | account number, amount | the money is added and the new balance is printed |
| 3 | Withdraw | account number, amount | the money is taken out if the balance covers it (for a credit account, the balance plus the spending limit) |
| 4 | Transfer | sender, receiver, amount | the money moves between two different accounts |
| 5 | Balance | account number | the current balance; for a credit account also the spending limit left |
| 6 | Transaction history | account number | the account's deposits, withdrawals and transfers, oldest first |
| 7 | Apply interest | nothing | 5% is added to every savings account |
| 8 | List accounts | nothing | every account with its owner, type and balance |
| 0 | Exit | nothing | the program ends |

After each action the program waits for Enter, then clears the screen and shows the menu again.

A wrong entry doesn't stop the program. Letters instead of an amount, an unknown account number or a transfer the balance can't cover print a message, and the menu comes back.

### Example session

The program waits for Enter after every action, then clears the screen and prints the menu again. Here the menu is shown once and the `Press Enter to continue...` lines are left out; what the user typed follows each prompt.

```text
───── Console Bank ─────
────────────────────────
1 - Open account
2 - Deposit
3 - Withdraw
4 - Transfer
5 - Balance
6 - Transaction history
7 - Apply interest
8 - List accounts
0 - Exit
────────────────────────
Choose option: 1
1 - CHECKING
2 - SAVINGS
3 - CREDIT
Account type: 1
Enter your owner name: Anya
Opened CHECKING account ACC-1 for Anya

Choose option: 1
1 - CHECKING
2 - SAVINGS
3 - CREDIT
Account type: 2
Enter your owner name: Borya
Opened SAVINGS account ACC-2 for Borya

Choose option: 2
Account ID: ACC-1
Amount: 100
Done. Balance of ACC-1: 100.00

Choose option: 4
From account ID: ACC-1
To account ID: ACC-2
Amount: 40
Done. From: ACC-1. Amount: 40 -> ACC-2: 40.00

Choose option: 4
From account ID: ACC-1
To account ID: ACC-2
Amount: 500
Insufficient funds on account ACC-1: requested 500, available 60.00

Choose option: 2
Account ID: ACC-1
Amount: abc
Error: Amount must be a number

Choose option: 6
Account ID: ACC-1
Deposit ACC-1: 100.00
Transfer from ACC-1 to ACC-2: 40.00

Choose option: 7
Interest applied to all savings accounts.

Choose option: 8
Bank accounts:
Owner: Anya, Type: CHECKING, ID: ACC-1, Balance: 60.00
Owner: Borya, Type: SAVINGS, ID: ACC-2, Balance: 42.00

Choose option: 0
Goodbye!
```

## Credit accounts

A credit account comes with a spending limit of 1,500. The balance never goes below zero; when a withdrawal or an outgoing transfer is bigger than the balance, the balance is used up first and the rest comes out of the spending limit.

A deposit to a credit account pays off the debt first. Only the part left over after the spending limit is back to 1,500 is added to the balance. Here `ACC-3` is a new credit account:

```text
Choose option: 3
Account ID: ACC-3
Amount: 200
Done. Balance of ACC-3: 0.00 and Spending limit: 1300.00

Choose option: 2
Account ID: ACC-3
Amount: 250
Done. Balance of ACC-3: 50.00 and Spending limit: 1500.00
```

## How money is handled

- Amounts are `BigDecimal`, parsed from the text you type, never `Double`. So `0.10 + 0.20` is exactly `0.30`, not `0.30000000000000004`.
- After every operation the balance is rounded to cents with `HALF_EVEN` (banker's rounding).
- An amount must be greater than zero, have no more than two decimal places and not exceed 1,000,000,000. A comma works as the decimal separator too: `10,50` is read as `10.50`.
- A transfer looks up both accounts before it touches either balance. If an account doesn't exist, the amount is invalid, the balance is too low or both numbers are the same, nothing changes.
- Only successful operations go into the history.

## How it's built

```text
src/main/kotlin/org/example/
├── Main.kt               the menu loop
├── model/
│   ├── Account.kt        AccountType, Account, CheckingAccount, SavingsAccount, CreditAccount
│   └── Transaction.kt    Deposit, Withdraw, Transfer
├── service/
│   └── Bank.kt           accounts, operations, history
├── exception/
│   └── Exceptions.kt     InsufficientFundsException, AccountNotFoundException
└── ui/
    ├── ConsoleMenu.kt    clears the screen, prints the menu, reads a choice, waits for Enter
    └── ConsoleInput.kt   reads names, amounts and account types
src/test/kotlin/org/example/   tests, in the same packages
```

```mermaid
classDiagram
    class Bank {
        -accounts: Map~String, Account~
        -transactions: List~Transaction~
        +openAccount(type, owner) String
        +deposit(id, amount)
        +withdraw(id, amount)
        +transfer(fromId, toId, amount)
        +balanceOf(id) String
        +getTransactionHistory(accountId) List~Transaction~
        +applyInterestToAll()
    }
    class Account {
        <<abstract>>
        +id: String
        +owner: String
        +type: AccountType
        +balance: BigDecimal
        +checkBalance() String
        +deposit(amount)
        +withdraw(amount)
    }
    class CheckingAccount
    class SavingsAccount {
        +interestRate: BigDecimal
        +applyInterest()
    }
    class CreditAccount {
        +creditLimit: BigDecimal
        +spendingLimit: BigDecimal
    }
    class Transaction {
        <<sealed>>
        +amount: BigDecimal
        +timestamp: Instant
    }
    class Deposit {
        +accountId: String
    }
    class Withdraw {
        +accountId: String
    }
    class Transfer {
        +fromId: String
        +toId: String
    }
    Bank "1" *-- "*" Account : holds
    Bank "1" *-- "*" Transaction : records
    Account <|-- CheckingAccount
    Account <|-- SavingsAccount
    Account <|-- CreditAccount
    Transaction <|-- Deposit
    Transaction <|-- Withdraw
    Transaction <|-- Transfer
```

`Bank` is the only class the menu talks to. It keeps the accounts in a map keyed by number, gives out numbers from a counter and appends every successful operation to the transaction list. An account's balance can be read from outside, but only `Account` and its subclasses can change it (`protected set`). `CreditAccount` overrides `deposit`, `withdraw` and `checkBalance` to work with the spending limit.

`Transaction` is a sealed class, so the history filter and the code that prints a transaction use `when` without an `else` branch. If a new kind of transaction is added, the compiler points to every place that has to handle it.

When a check fails, the code throws an exception: `InsufficientFundsException`, `AccountNotFoundException`, or `IllegalArgumentException` for cases like a negative amount or a transfer to the same account. The menu loop catches them, prints the message and shows the menu again.

## Tests

```bash
./gradlew test
```

| Test class | What it checks |
|---|---|
| `AccountTest` | deposits, withdrawals, rounding, amount validation, interest, credit account spending limit and debt repayment |
| `BankTest` | account numbers, transfers, what goes into the history, interest for savings accounts only, credit account errors |
| `ConsoleInputTest` | reading names, amounts with `.` or `,`, and account types |
| `ConsoleMenuTest` | how the menu is printed and how a choice is read, invalid ones included |
| `MainTest` | complete sessions: lines are fed to `main()` as keyboard input and the printed output is checked |

## Limitations

- Everything is kept in memory. Accounts and history are lost when the program exits, and numbering starts again from `ACC-1`.
- Interest changes the balance but isn't recorded in the transaction history.
- `CreditAccount` takes a credit limit (1,500 by default), but the menu has no way to set it, so every credit account opened from the menu gets 1,500.
- *List accounts* shows only the balance of a credit account, not the spending limit left.
