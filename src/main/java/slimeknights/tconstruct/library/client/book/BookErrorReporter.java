package slimeknights.tconstruct.library.client.book;

import lombok.extern.log4j.Log4j2;
import net.minecraft.client.Minecraft;
import slimeknights.mantle.client.book.data.BookData;
import slimeknights.mantle.client.book.data.PageData;
import slimeknights.mantle.client.book.data.SectionData;
import slimeknights.mantle.client.book.data.content.ContentError;
import slimeknights.mantle.client.book.transformer.BookTransformer;

import java.lang.reflect.Field;

/**
 * PORT (DJ3 1.21.1): two workarounds for Mantle 1.21 books, run as the last transformer.
 * <ul>
 *   <li>{@link ContentError} pages call {@code book.fontRenderer.width} directly, but the font is null unless the book uses the uniform font,
 *       so opening a book with a broken page crashed the game. Sets the font to the default one when missing.</li>
 *   <li>Mantle stores page load errors only inside the error page, logs the reason for each broken page so it can be fixed.</li>
 * </ul>
 */
@Log4j2
public class BookErrorReporter extends BookTransformer {
  public static final BookErrorReporter INSTANCE = new BookErrorReporter();

  private static Field errorStage;
  private static Field exception;
  static {
    try {
      errorStage = ContentError.class.getDeclaredField("errorStage");
      errorStage.setAccessible(true);
      exception = ContentError.class.getDeclaredField("exception");
      exception.setAccessible(true);
    } catch (ReflectiveOperationException e) {
      log.warn("Unable to access ContentError fields, book errors will not be logged", e);
    }
  }

  private BookErrorReporter() {}

  /** PORT (DJ3 1.21.1): sets the default font before any other transformer runs, as section transformers measure text during transform */
  public static final BookTransformer FONT = new BookTransformer() {
    @Override
    public void transform(BookData book) {
      if (book.fontRenderer == null) {
        book.fontRenderer = Minecraft.getInstance().font;
      }
    }
  };

  @Override
  public void transform(BookData book) {
    if (book.fontRenderer == null) {
      book.fontRenderer = Minecraft.getInstance().font;
    }
    for (SectionData section : book.sections) {
      for (PageData page : section.pages) {
        if (page.content instanceof ContentError error) {
          String stage = "?";
          Exception cause = null;
          try {
            if (errorStage != null) {
              stage = String.valueOf(errorStage.get(error));
              cause = (Exception) exception.get(error);
            }
          } catch (ReflectiveOperationException ignored) {}
          log.error("[DJ3 port] Book page error in section '{}' page '{}' (type {}): {}", section.name, page.name, page.type, stage, cause);
        }
      }
    }
  }
}
