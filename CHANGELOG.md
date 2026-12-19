# 2.0.0

Eccentric Tome has been rewritten and now runs on Fabric as well as NeoForge.

- **Now available for Fabric and NeoForge** on Minecraft 1.21.1 and 26.1.2.
- **Your tomes and configs keep working.** Tomes are saved exactly as before, so existing worlds update without losing any books, and the config file is unchanged. Fabric uses the same `config/eccentrictome-common.toml` file, edited by hand.

## New

- **Rename your tome in an anvil** and it keeps its name when you switch between books (#52).
- **More books work out of the box:** Tide's Fishing Journal, Auroral, Gaze, Malum's two encyclopedias, Neovitae and Silent Gear guide books (#49, #4).
- **Patchouli guide books are grouped under the mod they belong to**, so shift-right-clicking that mod's blocks opens the right book.

## Fixes

- **No more long startup without internet.** The online book list now downloads in the background and gives up after 5 seconds, instead of holding up loading for minutes (#53).
- **Tomes can be taken out of Refined Storage 2 again**, and other storage mods now see identical tomes as the same item (#2).
- **Removing a mod no longer deletes tomes holding its books.** Only that mod's books are dropped from the tome.
- **Changes to an open book are kept** when you switch back to the tome, and books keep their own names when taken out.
- **Attaching a book the tome already has no longer uses it up.** Open books and plain books can no longer be attached.
- **Shift-right-clicking a block opens the book the preview shows.** The preview showed the last book but opened the first.
- **A tome held in your off hand** now shows its own books.
- **The "Disable Overlay" option works**, and the preview hides while a menu is open.
- **The tome recipe unlocks in the recipe book again** once you pick up a book.
