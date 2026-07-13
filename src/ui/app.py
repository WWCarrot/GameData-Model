"""Tkinter interface for the game data module demo."""

import tkinter as tk
from tkinter import ttk

from src.models.game import Game
from src.services.game_service import GameService


class GameDataApp(tk.Tk):
    BG = "#F4F6F8"
    PANEL = "#FFFFFF"
    NAVY = "#16213E"
    TEAL = "#0F8B8D"
    ORANGE = "#F4A261"
    TEXT = "#263238"
    MUTED = "#6B7785"
    BORDER = "#D9E1E8"
    SEARCH_HINT = "\u641c\u7d22\u6e38\u620f\u540d\u79f0\u3001\u6807\u7b7e\u6216\u7b80\u4ecb"

    def __init__(self) -> None:
        super().__init__()
        self.title("\u6e38\u620f\u6570\u636e\u6a21\u5757")
        self.geometry("1220x720")
        self.minsize(1040, 650)
        self.configure(bg=self.BG)
        self._service = GameService()
        self._selected_game: Game | None = None

        self._configure_style()
        self._build_header()
        self._build_body()
        self._load_filter_options()
        self.refresh_games()

    def _configure_style(self) -> None:
        style = ttk.Style(self)
        style.theme_use("clam")
        style.configure(
            "Treeview", background=self.PANEL, fieldbackground=self.PANEL,
            foreground=self.TEXT, rowheight=38, borderwidth=0, font=("Segoe UI", 10),
        )
        style.configure(
            "Treeview.Heading", background="#EAF0F3", foreground=self.NAVY,
            relief="flat", font=("Segoe UI", 10, "bold"), padding=(8, 10),
        )
        style.map(
            "Treeview", background=[("selected", "#DDF2F0")],
            foreground=[("selected", self.TEXT)],
        )
        style.configure("TCombobox", padding=6, font=("Segoe UI", 10))

    def _build_header(self) -> None:
        header = tk.Frame(self, bg=self.NAVY, height=112)
        header.pack(fill="x")
        header.pack_propagate(False)

        title_area = tk.Frame(header, bg=self.NAVY)
        title_area.pack(side="left", padx=34, pady=19)
        tk.Label(title_area, text="\u6e38\u620f\u5e93", bg=self.NAVY, fg=self.ORANGE,
                 font=("Arial", 10, "bold")).pack(anchor="w")
        tk.Label(title_area, text="\u6e38\u620f\u6570\u636e\u4e2d\u5fc3", bg=self.NAVY, fg="white",
                 font=("Segoe UI", 21, "bold")).pack(anchor="w", pady=(2, 0))
        tk.Label(title_area, text="\u6e38\u620f\u5e93\u6d4f\u89c8  |  \u641c\u7d22\u7b5b\u9009  |  \u8be6\u60c5\u5c55\u793a",
                 bg=self.NAVY, fg="#B7C6D9", font=("Segoe UI", 10)).pack(anchor="w", pady=(2, 0))

        self._stats_frame = tk.Frame(header, bg=self.NAVY)
        self._stats_frame.pack(side="right", padx=34, pady=25)

    def _build_body(self) -> None:
        body = tk.Frame(self, bg=self.BG)
        body.pack(fill="both", expand=True, padx=24, pady=20)
        body.grid_columnconfigure(0, weight=3, minsize=690)
        body.grid_columnconfigure(1, weight=2, minsize=340)
        body.grid_rowconfigure(0, weight=1)
        self._build_library_panel(body)
        self._build_detail_panel(body)

    def _build_library_panel(self, parent: tk.Frame) -> None:
        library = tk.Frame(parent, bg=self.PANEL, highlightbackground=self.BORDER,
                           highlightthickness=1)
        library.grid(row=0, column=0, sticky="nsew", padx=(0, 14))
        library.grid_rowconfigure(2, weight=1)
        library.grid_columnconfigure(0, weight=1)

        tk.Label(library, text="\u6e38\u620f\u5e93", bg=self.PANEL, fg=self.NAVY,
                 font=("Segoe UI", 15, "bold")).grid(row=0, column=0, sticky="w", padx=20, pady=(18, 2))
        self.result_label = tk.Label(library, text="", bg=self.PANEL, fg=self.MUTED,
                                     font=("Segoe UI", 9))
        self.result_label.grid(row=0, column=0, sticky="e", padx=20, pady=(20, 2))

        filters = tk.Frame(library, bg=self.PANEL)
        filters.grid(row=1, column=0, sticky="ew", padx=20, pady=(14, 12))
        filters.grid_columnconfigure(0, weight=2)
        for column in range(1, 5):
            filters.grid_columnconfigure(column, weight=1)

        self.keyword_var = tk.StringVar()
        search = ttk.Entry(filters, textvariable=self.keyword_var, font=("Segoe UI", 10))
        search.grid(row=0, column=0, sticky="ew", padx=(0, 8), ipady=5)
        search.insert(0, self.SEARCH_HINT)
        search.bind("<FocusIn>", self._clear_search_hint)
        search.bind("<Return>", lambda _event: self.refresh_games())

        self.genre_var = tk.StringVar(value="\u5168\u90e8\u7c7b\u578b")
        self.platform_var = tk.StringVar(value="\u5168\u90e8\u5e73\u53f0")
        self.price_var = tk.StringVar(value="\u5168\u90e8\u4ef7\u683c")
        self.sort_var = tk.StringVar(value="\u8bc4\u5206\u4ece\u9ad8\u5230\u4f4e")
        self.genre_box = ttk.Combobox(filters, textvariable=self.genre_var, state="readonly")
        self.platform_box = ttk.Combobox(filters, textvariable=self.platform_var, state="readonly")
        self.price_box = ttk.Combobox(
            filters, textvariable=self.price_var, state="readonly",
            values=["\u5168\u90e8\u4ef7\u683c", "\u514d\u8d39", "\u00a51 - \u00a5100", "\u00a5101 - \u00a5200", "\u00a5201\u53ca\u4ee5\u4e0a"],
        )
        self.sort_box = ttk.Combobox(
            filters, textvariable=self.sort_var, state="readonly",
            values=["\u8bc4\u5206\u4ece\u9ad8\u5230\u4f4e", "\u4ef7\u683c\u4ece\u4f4e\u5230\u9ad8", "\u540d\u79f0\u6392\u5e8f"],
        )
        for index, box in enumerate((self.genre_box, self.platform_box, self.price_box, self.sort_box), start=1):
            box.grid(row=0, column=index, sticky="ew", padx=4)
            box.bind("<<ComboboxSelected>>", lambda _event: self.refresh_games())

        actions = tk.Frame(filters, bg=self.PANEL)
        actions.grid(row=1, column=0, columnspan=5, sticky="e", pady=(10, 0))
        tk.Button(actions, text="\u91cd\u7f6e", command=self.reset_filters, bg="#EAF0F3", fg=self.TEXT,
                  relief="flat", cursor="hand2", padx=13, pady=5,
                  font=("Segoe UI", 9)).pack(side="right", padx=(8, 0))
        tk.Button(actions, text="\u67e5\u8be2", command=self.refresh_games, bg=self.TEAL, fg="white",
                  activebackground="#0B7274", activeforeground="white", relief="flat", cursor="hand2",
                  padx=15, pady=5, font=("Segoe UI", 9, "bold")).pack(side="right")

        table_area = tk.Frame(library, bg=self.PANEL)
        table_area.grid(row=2, column=0, sticky="nsew", padx=20, pady=(0, 20))
        table_area.grid_rowconfigure(0, weight=1)
        table_area.grid_columnconfigure(0, weight=1)
        columns = ("name", "platforms", "genre", "rating", "price")
        self.tree = ttk.Treeview(table_area, columns=columns, show="headings", selectmode="browse")
        settings = {
            "name": ("\u6e38\u620f\u540d\u79f0", 180, "w"), "platforms": ("\u5e73\u53f0", 180, "w"),
            "genre": ("\u7c7b\u578b", 130, "w"), "rating": ("\u8bc4\u5206", 70, "center"),
            "price": ("\u4ef7\u683c", 80, "center"),
        }
        for column, (heading, width, anchor) in settings.items():
            self.tree.heading(column, text=heading)
            self.tree.column(column, width=width, minwidth=55, anchor=anchor, stretch=column != "rating")
        self.tree.grid(row=0, column=0, sticky="nsew")
        self.tree.bind("<<TreeviewSelect>>", self._on_game_select)
        self.tree.bind("<Double-1>", lambda _event: self.show_full_detail())
        scrollbar = ttk.Scrollbar(table_area, orient="vertical", command=self.tree.yview)
        scrollbar.grid(row=0, column=1, sticky="ns")
        self.tree.configure(yscrollcommand=scrollbar.set)

    def _build_detail_panel(self, parent: tk.Frame) -> None:
        detail = tk.Frame(parent, bg=self.PANEL, highlightbackground=self.BORDER,
                          highlightthickness=1)
        detail.grid(row=0, column=1, sticky="nsew")
        detail.grid_columnconfigure(0, weight=1)
        detail.grid_rowconfigure(4, weight=1)
        tk.Label(detail, text="\u6e38\u620f\u8be6\u60c5", bg=self.PANEL, fg=self.NAVY,
                 font=("Segoe UI", 15, "bold")).grid(row=0, column=0, sticky="w", padx=22, pady=(19, 6))
        self.detail_name = tk.Label(detail, text="\u8bf7\u4ece\u6e38\u620f\u5e93\u9009\u62e9\u4e00\u6b3e\u6e38\u620f", bg=self.PANEL, fg=self.TEXT,
                                    justify="left", anchor="w", wraplength=330,
                                    font=("Segoe UI", 16, "bold"))
        self.detail_name.grid(row=1, column=0, sticky="ew", padx=22, pady=(14, 4))
        self.detail_meta = tk.Label(detail, text="\u5e73\u53f0\u3001\u7c7b\u578b\u3001\u8bc4\u5206\u548c\u4ef7\u683c\u5c06\u5728\u6b64\u663e\u793a\u3002",
                                    bg=self.PANEL, fg=self.MUTED, justify="left", anchor="w", wraplength=330,
                                    font=("Segoe UI", 10))
        self.detail_meta.grid(row=2, column=0, sticky="ew", padx=22)
        self.tag_frame = tk.Frame(detail, bg=self.PANEL)
        self.tag_frame.grid(row=3, column=0, sticky="ew", padx=22, pady=(16, 4))
        self.detail_description = tk.Label(
            detail, text="\u6b64\u5904\u5df2\u9884\u7559\u5c01\u9762\u3001\u8d2d\u4e70\u94fe\u63a5\u3001\u6536\u85cf\u548c\u667a\u80fd\u63a8\u8350\u529f\u80fd\u3002",
            bg=self.PANEL, fg=self.TEXT, justify="left", anchor="nw", wraplength=330,
            font=("Segoe UI", 10), padx=0, pady=8,
        )
        self.detail_description.grid(row=4, column=0, sticky="new", padx=22)
        tk.Frame(detail, height=1, bg=self.BORDER).grid(row=5, column=0, sticky="ew", padx=22, pady=12)
        button_row = tk.Frame(detail, bg=self.PANEL)
        button_row.grid(row=6, column=0, sticky="ew", padx=22, pady=(0, 21))
        tk.Button(button_row, text="\u67e5\u770b\u5b8c\u6574\u4fe1\u606f", command=self.show_full_detail, bg=self.NAVY, fg="white",
                  activebackground="#24345A", activeforeground="white", relief="flat", cursor="hand2",
                  font=("Segoe UI", 10, "bold"), padx=13, pady=8).pack(side="left")
        tk.Button(button_row, text="\u6536\u85cf\uff08\u5f85\u63a5\u5165\uff09", command=self._show_future_hint, bg="#EAF0F3", fg=self.MUTED,
                  relief="flat", cursor="hand2", font=("Segoe UI", 9), padx=11, pady=8).pack(side="right")

    def _load_filter_options(self) -> None:
        genres, platforms = self._service.get_filter_options()
        self.genre_box["values"] = ["\u5168\u90e8\u7c7b\u578b", *genres]
        self.platform_box["values"] = ["\u5168\u90e8\u5e73\u53f0", *platforms]
        self._render_stats()

    def _render_stats(self) -> None:
        stats = self._service.get_statistics()
        items = [
            (stats["total"], "\u6536\u5f55\u6e38\u620f"), (stats["genres"], "\u6e38\u620f\u7c7b\u578b"),
            (stats["average_rating"], "\u5e73\u5747\u8bc4\u5206"), (stats["top_tag"], "\u70ed\u95e8\u6807\u7b7e"),
        ]
        for value, label in items:
            card = tk.Frame(self._stats_frame, bg="#21345A", padx=13, pady=6)
            card.pack(side="left", padx=4)
            tk.Label(card, text=value, bg="#21345A", fg="white", font=("Segoe UI", 12, "bold")).pack()
            tk.Label(card, text=label, bg="#21345A", fg="#B7C6D9", font=("Segoe UI", 8)).pack()

    def _clear_search_hint(self, _event: tk.Event) -> None:
        if self.keyword_var.get() == self.SEARCH_HINT:
            self.keyword_var.set("")

    def refresh_games(self) -> None:
        keyword = self.keyword_var.get()
        if keyword == self.SEARCH_HINT:
            keyword = ""
        games = self._service.list_games(
            keyword, self.genre_var.get(), self.platform_var.get(),
            self.price_var.get(), self.sort_var.get(),
        )
        for item in self.tree.get_children():
            self.tree.delete(item)
        for game in games:
            self.tree.insert(
                "", "end", iid=game.id,
                values=(game.name, " / ".join(game.platforms), game.genre, f"{game.rating:.1f}", game.price_text),
            )
        self.result_label.config(text=f"\u627e\u5230 {len(games)} \u6b3e\u6e38\u620f")
        if games:
            self.tree.selection_set(games[0].id)
            self.tree.focus(games[0].id)
            self._set_detail(games[0])
        else:
            self._set_detail(None)

    def reset_filters(self) -> None:
        self.keyword_var.set("")
        self.genre_var.set("\u5168\u90e8\u7c7b\u578b")
        self.platform_var.set("\u5168\u90e8\u5e73\u53f0")
        self.price_var.set("\u5168\u90e8\u4ef7\u683c")
        self.sort_var.set("\u8bc4\u5206\u4ece\u9ad8\u5230\u4f4e")
        self.refresh_games()

    def _on_game_select(self, _event: tk.Event) -> None:
        selected = self.tree.selection()
        if selected:
            self._set_detail(self._service.get_game(selected[0]))

    def _set_detail(self, game: Game | None) -> None:
        self._selected_game = game
        for widget in self.tag_frame.winfo_children():
            widget.destroy()
        if not game:
            self.detail_name.config(text="\u6ca1\u6709\u5339\u914d\u7684\u6e38\u620f")
            self.detail_meta.config(text="\u8bf7\u8c03\u6574\u641c\u7d22\u5173\u952e\u8bcd\u6216\u7b5b\u9009\u6761\u4ef6\u3002")
            self.detail_description.config(text="\u754c\u9762\u5c42\u548c\u6570\u636e\u5c42\u5df2\u5206\u79bb\uff0c\u4fbf\u4e8e\u540e\u7eed\u5bf9\u63a5\u670d\u52a1\u63a5\u53e3\u3002")
            return
        self.detail_name.config(text=game.name)
        self.detail_meta.config(
            text=f"{game.genre}  |  {game.price_text}  |  \u8bc4\u5206 {game.rating:.1f}\n"
                 f"\u5f00\u53d1\u5546\uff1a{game.developer}\n\u53d1\u552e\u65e5\u671f\uff1a{game.release_date}"
        )
        self.detail_description.config(text=game.description)
        for tag in game.tags:
            tk.Label(self.tag_frame, text=f"  {tag}  ", bg="#E5F3F2", fg="#087779",
                     font=("Segoe UI", 9), pady=3).pack(side="left", padx=(0, 5), pady=2)

    def show_full_detail(self) -> None:
        if not self._selected_game:
            self._show_future_hint("\u8bf7\u5148\u4ece\u6e38\u620f\u5e93\u4e2d\u9009\u62e9\u6e38\u620f\u3002")
            return
        game = self._selected_game
        dialog = tk.Toplevel(self)
        dialog.title(f"{game.name} | \u8be6\u60c5")
        dialog.geometry("540x440")
        dialog.minsize(480, 380)
        dialog.configure(bg=self.PANEL)
        dialog.transient(self)
        dialog.grab_set()
        tk.Label(dialog, text=game.name, bg=self.PANEL, fg=self.NAVY,
                 font=("Segoe UI", 20, "bold")).pack(anchor="w", padx=30, pady=(28, 8))
        tk.Label(dialog, text=f"{game.genre}  |  {game.price_text}  |  \u8bc4\u5206 {game.rating:.1f}",
                 bg=self.PANEL, fg=self.TEAL, font=("Segoe UI", 11, "bold")).pack(anchor="w", padx=30)
        tk.Label(dialog, text=f"\u5e73\u53f0\uff1a{' / '.join(game.platforms)}\n\u5f00\u53d1\u5546\uff1a{game.developer}\n"
                              f"\u53d1\u552e\u65e5\u671f\uff1a{game.release_date}", bg=self.PANEL, fg=self.MUTED,
                 justify="left", font=("Segoe UI", 10)).pack(anchor="w", padx=30, pady=18)
        tk.Label(dialog, text=game.description, bg=self.PANEL, fg=self.TEXT, justify="left", anchor="nw",
                 wraplength=470, font=("Segoe UI", 11)).pack(fill="x", padx=30, pady=(0, 15))
        tk.Label(dialog, text="\u6807\u7b7e\uff1a" + "  |  ".join(game.tags), bg="#EAF0F3", fg=self.TEXT,
                 font=("Segoe UI", 10), padx=12, pady=7).pack(anchor="w", padx=30)
        tk.Button(dialog, text="\u5173\u95ed", command=dialog.destroy, bg=self.NAVY, fg="white", relief="flat",
                  cursor="hand2", padx=22, pady=7, font=("Segoe UI", 10, "bold")).pack(anchor="e", padx=30, pady=28)

    def _show_future_hint(self, message: str = "\u6536\u85cf\u529f\u80fd\u5c06\u5728\u540e\u7eed\u5bf9\u63a5\u3002") -> None:
        dialog = tk.Toplevel(self)
        dialog.title("\u529f\u80fd\u9884\u7559")
        dialog.geometry("360x165")
        dialog.resizable(False, False)
        dialog.configure(bg=self.PANEL)
        dialog.transient(self)
        tk.Label(dialog, text="\u529f\u80fd\u9884\u7559", bg=self.PANEL, fg=self.NAVY,
                 font=("Segoe UI", 14, "bold")).pack(pady=(25, 9))
        tk.Label(dialog, text=message, bg=self.PANEL, fg=self.TEXT, wraplength=300,
                 font=("Segoe UI", 10)).pack(padx=25)
        tk.Button(dialog, text="\u77e5\u9053\u4e86", command=dialog.destroy, bg=self.TEAL, fg="white", relief="flat",
                  cursor="hand2", padx=16, pady=5).pack(pady=17)
