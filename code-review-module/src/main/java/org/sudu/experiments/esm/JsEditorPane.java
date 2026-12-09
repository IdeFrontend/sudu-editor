package org.sudu.experiments.esm;

import org.sudu.experiments.js.JsArrayReader;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.core.JSString;

/**
 * Scroll, caret, highlight and viewport API shared by an editor and a side diff.
 */
public interface JsEditorPane extends JSObject {

  /**
   * Called with the absolute vertical scroll position, in device pixels,
   * on every user driven vertical scroll: mouse wheel, scrollbar drag,
   * keyboard paging, caret reveal and {@link #setVScrollPos}.
   *
   * Note the view is rendered to a canvas and has no DOM scrollbar,
   * so this callback is the only way to observe its vertical scroll.
   */
  @JSFunctor
  interface VScrollListener extends JSObject {
    void onVScroll(int vScrollPos);
  }

  /** Registers a vertical scroll observer, replacing any previous one. */
  void setVScrollListener(VScrollListener listener);

  /**
   * Called with the caret's line, 1-based to match
   * {@link JsIEditorView#getPosition}, whenever the caret moves to a
   * different line: arrow keys, Home/End, Page Up/Down, mouse click and
   * drag, goto definition/declaration, {@link JsIEditorView#setPosition} and
   * {@link #setCaretPos}.
   *
   * Column-only moves within one line are not reported, except the first
   * move after the listener is installed: that one is reported even when the
   * line stays the same.
   */
  @JSFunctor
  interface CaretListener extends JSObject {
    void onCaretLine(int lineNumber);
  }

  /** Registers a caret line observer, replacing any previous one. */
  void setCaretListener(CaretListener listener);

  /**
   * Moves the caret to {@code pos} and collapses the selection there.
   * Line and column are 1-based document coordinates, matching {@link JsPosition}.
   *
   * Scrolls when the caret is outside the viewport or in its top or bottom
   * line. The vertical scroll listener fires only when the scroll position
   * changes.
   *
   * The caret listener fires when the line changes. The first call after
   * {@link #setCaretListener} also fires when the line stays the same.
   *
   * The caret and selection live on this view's text model, so every pane of
   * that document shares them. This call repaints only this view. Scroll
   * position and the canvas stay on each view.
   */
  void setCaretPos(JsPosition pos);

  /**
   * Current caret position. Line and column are 1-based, matching
   * {@link JsPosition}.
   */
  JsPosition getCaretPos();

  /** Current vertical scroll position, in device pixels. */
  int getVScrollPos();

  /** Sets the vertical scroll position, in device pixels. Notifies the listener. */
  void setVScrollPos(int vScrollPos);

  /**
   * Shows or hides the vertical scroll bar. When hidden the bar is not drawn
   * and takes no mouse input, but wheel, keyboard and {@link #setVScrollPos}
   * still scroll the view.
   */
  void setVScrollVisible(boolean visible);

  /**
   * Shows or hides the code map, the colored strip of inserted, deleted and
   * edited lines. Drawn only when a diff model is set. When hidden the strip
   * is not drawn and the map itself takes no mouse input; its width is
   * returned to the text. The vertical scroll bar on that edge still
   * receives clicks when the content is taller than the viewport.
   */
  void setCodeMapVisible(boolean visible);

  /** Height of a single line, in device pixels. */
  int getLineHeight();

  /**
   * Font size the view rasterizes text at, in device pixels - the same unit as
   * every other pixel value this API reports. Divide by
   * {@link #getDevicePixelRatio} for the CSS pixels a DOM element needs.
   *
   * This is the size the view's font was created with, so it is not rounded
   * and dividing it back by the device pixel ratio returns the exact CSS pixel
   * size, including on fractional ratios such as 1.25.
   *
   * 0 before the view has resolved its font.
   */
  double getFontSize();

  /**
   * CSS font family name the view renders text with, e.g. {@code "Consolas"}.
   *
   * null before the view has resolved its font.
   */
  JSString getFontFamily();

  /** Number of lines that fit in the viewport. */
  int getViewportRows();

  /**
   * Number of lines in the laid-out view.
   *
   * Without diff alignment this is the document length. A side diff aligns
   * the two documents, and once diff ranges are applied the count is the
   * padded view length: the sum of {@code max(lenL, lenR)} over those ranges.
   * On the shorter side that is larger than the document. Before the ranges
   * are applied the mapping is still identity, so the two counts match.
   *
   * {@link #setCaretPos} uses document lines and clamps to the document, so a
   * line taken from this count can fall past the last document line on the
   * short side.
   *
   * The scrollbar track is this count plus five blank lines under the text.
   * {@link #getMaxVScrollPos} is
   * {@code max(0, (getNumLines() + 5) * getLineHeight() - getEditorHeight())},
   * and it is 0 when that track fits in the viewport. Use
   * {@link #getMaxVScrollPos} as the scroll limit. {@code getNumLines() * getLineHeight()}
   * is neither that limit nor the full track.
   */
  int getNumLines();

  /** Maximum vertical scroll position, in device pixels. */
  int getMaxVScrollPos();

  /** Editor height in device pixels. */
  int getEditorHeight();

  /** Window.devicePixelRatio, used to convert device pixels to CSS pixels. */
  double getDevicePixelRatio();

  void highlightRanges(JsArrayReader<JsRange> ranges);
  void selectNextRange();
  void selectPrevRange();
}
