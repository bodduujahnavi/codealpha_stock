import json
import random
from datetime import datetime

class Stock:
    def __init__(self, symbol, name, price):
        self.symbol = symbol
        self.name = name
        self.price = price

    def update_price(self):
        change = random.uniform(-0.05, 0.05)
        self.price = round(self.price * (1 + change), 2)

class Market:
    def __init__(self):
        self.stocks = {
            "AAPL": Stock("AAPL", "Apple Inc.", 150.00),
            "GOOGL": Stock("GOOGL", "Alphabet Inc.", 2800.00),
            "TSLA": Stock("TSLA", "Tesla Inc.", 700.00),
            "AMZN": Stock("AMZN", "Amazon.com Inc.", 3400.00)
        }

    def display_market(self):
        print("\n--- Market Prices ---")
        for stock in self.stocks.values():
            stock.update_price()
            print(f"{stock.symbol}: ${stock.price}")

    def get_stock(self, symbol):
        return self.stocks.get(symbol)

class Transaction:
    def __init__(self, type_, symbol, quantity, price, time=None):
        self.type = type_
        self.symbol = symbol
        self.quantity = quantity
        self.price = price
        self.time = time if time else datetime.now().strftime("%Y-%m-%d %H:%M:%S")

    def __str__(self):
        return f"[{self.time}] {self.type.upper()} {self.quantity} x {self.symbol} @ ${self.price}"

class User:
    def __init__(self, name, balance=10000.00):
        self.name = name
        self.balance = balance
        self.portfolio = {}  # symbol -> quantity
        self.transactions = []

    def buy_stock(self, stock, quantity):
        total_cost = stock.price * quantity
        if self.balance >= total_cost:
            self.balance -= total_cost
            self.portfolio[stock.symbol] = self.portfolio.get(stock.symbol, 0) + quantity
            self.transactions.append(Transaction("buy", stock.symbol, quantity, stock.price))
            print(f"Bought {quantity} shares of {stock.symbol} for ${total_cost:.2f}")
        else:
            print("Insufficient funds!")

    def sell_stock(self, stock, quantity):
        owned = self.portfolio.get(stock.symbol, 0)
        if owned >= quantity:
            self.portfolio[stock.symbol] -= quantity
            revenue = stock.price * quantity
            self.balance += revenue
            self.transactions.append(Transaction("sell", stock.symbol, quantity, stock.price))
            print(f"Sold {quantity} shares of {stock.symbol} for ${revenue:.2f}")
        else:
            print("Not enough shares to sell!")

    def view_portfolio(self, market):
        print("\n--- Portfolio ---")
        total_value = self.balance
        for symbol, qty in self.portfolio.items():
            stock = market.get_stock(symbol)
            value = qty * stock.price
            print(f"{symbol}: {qty} shares @ ${stock.price:.2f} = ${value:.2f}")
            total_value += value
        print(f"Cash Balance: ${self.balance:.2f}")
        print(f"Total Portfolio Value: ${total_value:.2f}")

    def view_transactions(self):
        print("\n--- Transactions ---")
        for tx in self.transactions:
            print(tx)

    def save_data(self, filename):
        data = {
            "name": self.name,
            "balance": self.balance,
            "portfolio": self.portfolio,
            "transactions": [tx.__dict__ for tx in self.transactions]
        }
        with open(filename, "w") as f:
            json.dump(data, f)
        print("Portfolio saved.")

    def load_data(self, filename):
        try:
            with open(filename, "r") as f:
                data = json.load(f)
                self.name = data["name"]
                self.balance = data["balance"]
                self.portfolio = data["portfolio"]
                self.transactions = [Transaction(**tx) for tx in data["transactions"]]
            print("Portfolio loaded.")
        except FileNotFoundError:
            print("No saved portfolio found.")

def main():
    market = Market()
    user = User("Alice")

    user.load_data("portfolio.json")

    while True:
        print("\n1. View Market")
        print("2. Buy Stock")
        print("3. Sell Stock")
        print("4. View Portfolio")
        print("5. View Transactions")
        print("6. Save & Exit")

        choice = input("Select an option: ")

        if choice == "1":
            market.display_market()
        elif choice == "2":
            symbol = input("Enter stock symbol to buy: ").upper()
            quantity = int(input("Enter quantity: "))
            stock = market.get_stock(symbol)
            if stock:
                user.buy_stock(stock, quantity)
            else:
                print("Invalid symbol.")
        elif choice == "3":
            symbol = input("Enter stock symbol to sell: ").upper()
            quantity = int(input("Enter quantity: "))
            stock = market.get_stock(symbol)
            if stock:
                user.sell_stock(stock, quantity)
            else:
                print("Invalid symbol.")
        elif choice == "4":
            user.view_portfolio(market)
        elif choice == "5":
            user.view_transactions()
        elif choice == "6":
            user.save_data("portfolio.json")
            break
        else:
            print("Invalid choice!")

if __name__ == "__main__":
    main()
