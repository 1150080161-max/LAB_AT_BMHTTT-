import argparse
import base64
import binascii
import os
import tkinter as tk
from tkinter import filedialog, messagebox, ttk

from cryptography.hazmat.primitives import padding
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes


def to_b64(data: bytes) -> str:
    return base64.b64encode(data).decode("ascii")


def from_b64(value: str, label: str) -> bytes:
    try:
        return base64.b64decode(value.strip(), validate=True)
    except (binascii.Error, ValueError) as error:
        raise ValueError(f"{label} phải là Base64 hợp lệ.") from error


def new_key() -> str:
    return to_b64(os.urandom(32))


def new_iv() -> str:
    return to_b64(os.urandom(16))


def validate(key_b64: str, iv_b64: str) -> tuple[bytes, bytes]:
    key = from_b64(key_b64, "Key")
    iv = from_b64(iv_b64, "IV")
    if len(key) != 32:
        raise ValueError("Key AES phải đúng 32 byte (256 bit)!")
    if len(iv) != 16:
        raise ValueError("IV phải đúng 16 byte (128 bit)!")
    return key, iv


def encrypt(plaintext: str, key_b64: str, iv_b64: str) -> str:
    key, iv = validate(key_b64, iv_b64)
    padder = padding.PKCS7(algorithms.AES.block_size).padder()
    padded = padder.update(plaintext.encode("utf-8")) + padder.finalize()
    encryptor = Cipher(algorithms.AES(key), modes.CBC(iv)).encryptor()
    ciphertext = encryptor.update(padded) + encryptor.finalize()
    return to_b64(ciphertext)


def decrypt(ciphertext_b64: str, key_b64: str, iv_b64: str) -> str:
    key, iv = validate(key_b64, iv_b64)
    ciphertext = from_b64(ciphertext_b64, "Ciphertext")
    block_size_bytes = algorithms.AES.block_size // 8
    if not ciphertext or len(ciphertext) % block_size_bytes != 0:
        raise ValueError("Ciphertext AES-CBC không hợp lệ.")

    decryptor = Cipher(algorithms.AES(key), modes.CBC(iv)).decryptor()
    padded = decryptor.update(ciphertext) + decryptor.finalize()
    unpadder = padding.PKCS7(algorithms.AES.block_size).unpadder()
    plaintext = unpadder.update(padded) + unpadder.finalize()
    return plaintext.decode("utf-8")


def to_file(iv_b64: str, ciphertext_b64: str) -> str:
    return f"IV={iv_b64.strip()}\n{ciphertext_b64.strip()}\n"


def from_file(content: str) -> tuple[str, str]:
    lines = content.strip().splitlines()
    if len(lines) != 2 or not lines[0].startswith("IV="):
        raise ValueError("Tệp phải gồm dòng IV=Base64 và dòng ciphertext.")
    iv_b64 = lines[0][3:].strip()
    ciphertext_b64 = lines[1].strip()
    if not ciphertext_b64:
        raise ValueError("Tệp không có ciphertext.")
    return iv_b64, ciphertext_b64


def self_test() -> None:
    key = to_b64(bytes(range(32)))
    iv = to_b64(bytes(range(16)))
    text = "Xin chào Lab 2 - AES-CBC!"
    ciphertext = encrypt(text, key, iv)
    if decrypt(ciphertext, key, iv) != text:
        raise AssertionError("AES-CBC round-trip không khớp.")
    saved_iv, saved_ciphertext = from_file(to_file(iv, ciphertext))
    if saved_iv != iv or saved_ciphertext != ciphertext:
        raise AssertionError("Định dạng file AES-CBC không khớp.")
    try:
        decrypt(to_b64(b"\x00"), key, iv)
    except ValueError:
        pass
    else:
        raise AssertionError("Ciphertext sai độ dài không bị từ chối.")
    try:
        validate(to_b64(b"short"), iv)
    except ValueError:
        pass
    else:
        raise AssertionError("Key sai kích thước không bị từ chối.")
    if len(from_b64(new_key(), "Key")) != 32:
        raise AssertionError("Sinh Key không đúng kích thước.")
    if len(from_b64(new_iv(), "IV")) != 16:
        raise AssertionError("Sinh IV không đúng kích thước.")


class AesCbcApp:
    def __init__(self, root: tk.Tk) -> None:
        self.root = root
        root.title("BÀI NÂNG CAO 02 - AES-256-CBC (Python)")
        root.geometry("780x620")
        root.minsize(700, 540)

        container = ttk.Frame(root, padding=14)
        container.pack(fill="both", expand=True)
        container.columnconfigure(0, weight=1)
        container.rowconfigure(3, weight=1)
        container.rowconfigure(6, weight=1)

        title = ttk.Label(
            container,
            text="BÀI NÂNG CAO 02 - AES-256-CBC",
            font=("Arial", 18, "bold"),
        )
        title.grid(row=0, column=0, sticky="w", pady=(0, 12))

        key_frame = ttk.LabelFrame(container, text="Key (Base64, 32 byte)")
        key_frame.grid(row=1, column=0, sticky="ew", pady=5)
        key_frame.columnconfigure(0, weight=1)
        self.key_entry = ttk.Entry(key_frame)
        self.key_entry.grid(row=0, column=0, sticky="ew", padx=8, pady=8)
        self.key_entry.insert(0, new_key())
        ttk.Button(key_frame, text="Generate Key", command=self.generate_key).grid(
            row=0, column=1, padx=8, pady=8
        )

        iv_frame = ttk.LabelFrame(container, text="IV (Base64, 16 byte)")
        iv_frame.grid(row=2, column=0, sticky="ew", pady=5)
        iv_frame.columnconfigure(0, weight=1)
        self.iv_entry = ttk.Entry(iv_frame)
        self.iv_entry.grid(row=0, column=0, sticky="ew", padx=8, pady=8)
        self.iv_entry.insert(0, new_iv())
        ttk.Button(iv_frame, text="Generate IV", command=self.generate_iv).grid(
            row=0, column=1, padx=8, pady=8
        )

        ttk.Label(container, text="Plaintext:").grid(
            row=3, column=0, sticky="sw", pady=(8, 2)
        )
        self.plaintext = self._text_area(container, row=4)
        container.rowconfigure(4, weight=1)

        buttons = ttk.Frame(container)
        buttons.grid(row=5, column=0, sticky="ew", pady=8)
        ttk.Button(buttons, text="Encrypt", command=self.encrypt_text).pack(
            side="left", padx=(0, 6)
        )
        ttk.Button(buttons, text="Decrypt", command=self.decrypt_text).pack(
            side="left", padx=6
        )
        ttk.Button(buttons, text="Save File", command=self.save_file).pack(
            side="left", padx=6
        )
        ttk.Button(buttons, text="Open File", command=self.open_file).pack(
            side="left", padx=6
        )

        ttk.Label(container, text="Ciphertext (Base64):").grid(
            row=6, column=0, sticky="sw", pady=(2, 2)
        )
        self.ciphertext = self._text_area(container, row=7)
        container.rowconfigure(7, weight=1)

        self.status = tk.StringVar(value="Sẵn sàng.")
        ttk.Label(container, textvariable=self.status).grid(
            row=8, column=0, sticky="w", pady=(8, 0)
        )

    @staticmethod
    def _text_area(parent: ttk.Frame, row: int) -> tk.Text:
        frame = ttk.Frame(parent)
        frame.grid(row=row, column=0, sticky="nsew")
        frame.columnconfigure(0, weight=1)
        frame.rowconfigure(0, weight=1)
        text = tk.Text(frame, height=5, wrap="word")
        text.grid(row=0, column=0, sticky="nsew")
        scroll = ttk.Scrollbar(frame, orient="vertical", command=text.yview)
        scroll.grid(row=0, column=1, sticky="ns")
        text.configure(yscrollcommand=scroll.set)
        return text

    def generate_key(self) -> None:
        self.key_entry.delete(0, tk.END)
        self.key_entry.insert(0, new_key())
        self.status.set("Đã sinh Key 256 bit.")

    def generate_iv(self) -> None:
        self.iv_entry.delete(0, tk.END)
        self.iv_entry.insert(0, new_iv())
        self.status.set("Đã sinh IV mới.")

    def encrypt_text(self) -> None:
        try:
            self.generate_iv()
            ciphertext = encrypt(
                self.plaintext.get("1.0", "end-1c"),
                self.key_entry.get(),
                self.iv_entry.get(),
            )
            self.ciphertext.delete("1.0", tk.END)
            self.ciphertext.insert("1.0", ciphertext)
            self.status.set("Mã hóa AES-CBC thành công.")
        except (ValueError, UnicodeError) as error:
            messagebox.showerror("Lỗi", str(error), parent=self.root)
            self.status.set("Mã hóa thất bại.")

    def decrypt_text(self) -> None:
        try:
            plaintext = decrypt(
                self.ciphertext.get("1.0", "end-1c"),
                self.key_entry.get(),
                self.iv_entry.get(),
            )
            self.plaintext.delete("1.0", tk.END)
            self.plaintext.insert("1.0", plaintext)
            self.status.set("Giải mã AES-CBC thành công.")
        except (ValueError, UnicodeError) as error:
            messagebox.showerror("Lỗi", str(error), parent=self.root)
            self.status.set("Giải mã thất bại.")

    def save_file(self) -> None:
        ciphertext = self.ciphertext.get("1.0", "end-1c")
        if not ciphertext.strip():
            messagebox.showerror(
                "Lỗi", "Chưa có ciphertext để lưu.", parent=self.root
            )
            return
        path = filedialog.asksaveasfilename(
            parent=self.root,
            defaultextension=".txt",
            filetypes=[("Text files", "*.txt"), ("All files", "*.*")],
            initialfile="AES_CBC_Ciphertext.txt",
        )
        if not path:
            return
        try:
            with open(path, "w", encoding="utf-8", newline="\n") as file:
                file.write(to_file(self.iv_entry.get(), ciphertext))
            self.status.set(f"Đã lưu: {path}")
        except OSError as error:
            messagebox.showerror("Lỗi ghi file", str(error), parent=self.root)

    def open_file(self) -> None:
        path = filedialog.askopenfilename(
            parent=self.root,
            filetypes=[("Text files", "*.txt"), ("All files", "*.*")],
        )
        if not path:
            return
        try:
            with open(path, "r", encoding="utf-8") as file:
                iv_b64, ciphertext_b64 = from_file(file.read())
            validate(self.key_entry.get(), iv_b64)
            self.iv_entry.delete(0, tk.END)
            self.iv_entry.insert(0, iv_b64)
            self.ciphertext.delete("1.0", tk.END)
            self.ciphertext.insert("1.0", ciphertext_b64)
            self.status.set(f"Đã mở: {path}")
        except (OSError, ValueError, UnicodeError) as error:
            messagebox.showerror("Lỗi mở file", str(error), parent=self.root)


def main() -> None:
    parser = argparse.ArgumentParser(description="AES-256-CBC demo GUI")
    parser.add_argument(
        "--self-test",
        action="store_true",
        help="Chạy kiểm thử AES-CBC không mở giao diện.",
    )
    args = parser.parse_args()
    if args.self_test:
        self_test()
        print("AES-CBC self-test: PASS")
        return

    root = tk.Tk()
    AesCbcApp(root)
    root.mainloop()


if __name__ == "__main__":
    main()
