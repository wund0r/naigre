# NaIgre: help

NaIgre lets you view several books or images at once and switch between them quickly.

## Quickstart

Here's how to get started. More features are described below.

1. Tap **Add file** at the top and choose a PDF you'd like to read.
2. Tap **Read** at the top to open the book. You can turn pages by swiping or tapping the left and right edges of the screen. But page turning isn't the main way to get around!
3. Tap the Search button at the bottom right (it's always there) to open the search overlay.
4. Enter a heading from the book to see matching results. If your PDF has no table of contents, I'll explain below how to add one quickly and easily.
5. Tap a result to jump to it. **+** opens the result in a new tab (tabs are at the bottom), while **◨** opens it in the reference pane, splitting the screen in two.
6. Hold the Search button to search the full text. Results will appear in the reference pane almost immediately.
7. Like it? Gather all your campaign files into one folder and tap **Add folder** to search everything, everywhere, all at once!

Here's an example campaign folder:

```
mines_of_phyrphyrphyr/
├── rules.pdf
├── monsters.pdf
├── monsters.txt <- custom table of contents, explained below
├── notes.md
├── house_rules.md
└── maps/
    ├── road.jpg
    ├── tavern.jpg
    └── cult_hideout.jpg
```

> NaIgre reads files directly — don't remove them from your device.

Now you can move between your campaign materials in a flash! More features are described below.

## What files are supported?

- **PDF:** links, bookmarks, and annotations are supported.
- **Image folders:** each folder is an album, and you can find any image in it by filename.
- **Markdown:** one `.md` note counts as one book. NaIgre treats Markdown headings as bookmarks, so you can find them quickly. Embedded images are not displayed.

## Links in Markdown notes

`[[downtime.pdf#page=12|Carousing]]` appears as **Carousing** and opens page 12 of the PDF. `[[maps/level 3.jpg]]` appears as **level 3.jpg** and opens that image. A link to a PDF or Markdown note without a page number opens the start of the document.

Tap a link to open it in a new tab or switch to its existing tab. Hold the link to open it in the reference pane.

`[[Pepe]]` opens `Pepe.md`. Use `[[Pepe|the innkeeper]]` to give the link a different label. If several notes on the table share a name, choose one or include its folder, as in `[[NPCs/Pepe]]`. For notes imported from a campaign folder, `[[../NPCs/Pepe]]` starts from the folder containing the current note.

`[[Pepe#Secrets]]` opens the **Secrets** heading. `[[#Round 2]]` jumps within the note and pane you’re reading, revealing the heading even if it was folded. If a heading occurs twice, the first one wins. Include its parent to select another, as in `[[Pepe#Act II#Secrets]]`.

Paths such as `maps/level 3.jpg` are relative to the campaign folder. Inside a Markdown table cell, escape the label separator like this: `[[downtime.pdf#page=12\|Carousing]]`.

[Obsidian](https://obsidian.md/) uses the same link format, so you can write your notes there and read them in NaIgre.

## Interface tips (and more)

- Tap **+** beside a search result to open it in a new tab. Hold **+** to open several results in background tabs from the same search. An open result shows **✓** in place of **+**. Tap it to switch to that tab.
- Hold a tab name to move it into the reference pane. Hold the document indicator in the reference pane to make it a regular tab and close the pane.
- When the search field is empty, recent searches appear on the left and recently closed tabs on the right. Tap a search to repeat it with its saved mode and scope. Tap a closed tab to restore it in the current tab. Use **+** for a new tab (hold for a background tab) or **◨** for the reference pane.
- Double-tap a tab name or the reference pane title to return to the position where you first opened it.
- Tap headings in Markdown notes to fold them. It works here too :)
- Tap the page number at the top right to open a specific page in a new tab named **Page 12**, for example.
- Turn on fullscreen in **Menu → Interface**. The app will even appear over the lock screen, so you can read without unlocking your tablet or phone.
- The app supports landscape and portrait orientations; the reference pane moves to a different position when the layout changes.
- Change the theme in **Menu → Interface**.
- **Menu → Reading view** lets you read PDFs as spreads and skip the cover if the pages don't line up properly.
- You can use Syncthing or Resilio Sync to keep your campaign folder in sync across devices.

## Campaign management: table and tags

By default, every item you add goes on the **table**, meaning you can access them all at once. If you don't need a particular book on the table right now, uncheck it in the **Library**.

If you'd like separate tables for different campaigns, use **tags**. Assign tags to an item from its **⋮** menu. Your tags appear at the top. Tap a tag to show its items, or hold it for group actions.

Each item gets its own color by default, so it's easy to tell which book a search result came from. You can choose a custom color for a book from its **⋮** menu in the Library.

You can also **Forget** a book. This removes it and all its associated data from NaIgre, but leaves the original file untouched: the app is read-only.

## If your PDF has no table of contents

You can fix that without editing the PDF. Place a text file with the same name beside it, such as `book_name.txt` for `book_name.pdf`. NaIgre reads each entry as a bookmark.

The syntax is a bookmark name, two colons, and a page number:

```text
Cult Hideout::40
Level 2::80
Great Cavern::123
Appendix::150
```

Use the PDF's actual page numbers, starting at 1, rather than the numbers printed on the pages: they don't always match.

If your table of contents needs a hierarchy, use `#` headings as in Markdown:

```text
# Cult Hideout::40
## Level 2::80
Great Cavern::123
---
Appendix::150
```

In this example, searching for “cavern” returns “Cult Hideout > Level 2 > Great Cavern”. Headings without page numbers group entries; `---` resets the hierarchy.

Put a matching `.txt` file, such as `book_name.txt`, beside `book_name.pdf` to import the table of contents automatically when you add the folder. Or import the `.txt` file manually from the book's **⋮ → Import txt TOC** menu.

## Files and troubleshooting

- Changed a file? NaIgre usually reloads the file automatically. If it doesn't, you can rescan the item from the book's **⋮** menu.
- Full-text search in PDFs needs a text layer. It won't work on a scanned book until you run OCR on it with another tool.
- Uninstalling the app or clearing its data removes your library information and history. Your source files stay on the device.
- Have feedback? Message @wund0r on Telegram or email naigre@testchamber.one.
