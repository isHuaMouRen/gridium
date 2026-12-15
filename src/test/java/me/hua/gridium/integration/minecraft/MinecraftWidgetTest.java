package me.hua.gridium.integration.minecraft;

import me.hua.gridium.controls.Rectangle;
import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.HorizontalAlignment;
import me.hua.gridium.core.Rect;
import me.hua.gridium.core.RenderTransform;
import me.hua.gridium.core.Size;
import me.hua.gridium.core.Thickness;
import me.hua.gridium.core.VerticalAlignment;
import me.hua.gridium.layout.Grid;
import me.hua.gridium.layout.StackPanel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinecraftWidgetTest {
	@Test
	void screenInitRecreatesAndLayoutAdaptsNativeWidget() {
		WidgetLifecycleScreen screen = new WidgetLifecycleScreen();

		screen.initializeForTest();

		assertTrue(screen.hasWidget());
		assertTrue(screen.gridContainsWidget());
		assertEquals(0, screen.getNativeWidget().getX());
		assertEquals(0, screen.getNativeWidget().getY());
		assertEquals(300, screen.getNativeWidget().getWidth());
		assertEquals(100, screen.getNativeWidget().getHeight());
	}

	@Test
	void screenResizeRebuildsWidgetsAndReappliesNewGridBounds() {
		WidgetLifecycleScreen screen = new WidgetLifecycleScreen();
		screen.initializeForTest();
		Button oldWidget = screen.getNativeWidget();

		screen.resize(500, 300);

		assertFalse(screen.children().contains(oldWidget));
		assertTrue(screen.children().contains(screen.getNativeWidget()));
		assertFalse(oldWidget == screen.getNativeWidget());
		assertEquals(0, screen.getNativeWidget().getX());
		assertEquals(0, screen.getNativeWidget().getY());
		assertEquals(500, screen.getNativeWidget().getWidth());
		assertEquals(300, screen.getNativeWidget().getHeight());
		assertTrue(screen.gridContainsWidget());
	}

	@Test
	void screenSwitchAndCloseNotifyLifecycleWithoutRetainingOldRegistration() {
		WidgetLifecycleScreen first = new WidgetLifecycleScreen();
		WidgetLifecycleScreen second = new WidgetLifecycleScreen();
		first.initializeForTest();
		second.initializeForTest();
		Button firstWidget = first.getNativeWidget();

		first.removeFromScreen();
		second.addToScreen();
		first.closeForTest();

		assertTrue(first.wasRemoved);
		assertTrue(second.wasAdded);
		assertTrue(first.wasClosed);
		assertFalse(first.children().contains(firstWidget));
		assertTrue(second.children().contains(second.getNativeWidget()));
	}

	@Test
	void panelMigrationAndClearPreserveScreenRegistrationUntilExplicitlyRemoved() {
		WidgetTestScreen screen = new WidgetTestScreen();
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build();
		screen.addTestWidget(widget);
		MinecraftWidget element = new MinecraftWidget(widget);
		Grid firstPanel = new Grid();
		Grid secondPanel = new Grid();

		firstPanel.add(element);
		assertTrue(screen.children().contains(widget));

		assertTrue(firstPanel.remove(element));
		assertTrue(screen.children().contains(widget));

		secondPanel.add(element);
		secondPanel.measure(new Size(160.0, 100.0));
		secondPanel.arrange(new Rect(20.0, 30.0, 160.0, 100.0));
		assertTrue(screen.children().contains(widget));
		assertEquals(20, widget.getX());
		assertEquals(30, widget.getY());

		secondPanel.clear();
		assertNull(element.getParent());
		assertTrue(screen.children().contains(widget));

		screen.removeTestWidget(widget);
		assertFalse(screen.children().contains(widget));
	}

	@Test
	void panelClearDoesNotClearSeparateScreenWidgetRegistration() {
		WidgetTestScreen screen = new WidgetTestScreen();
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build();
		screen.addTestWidget(widget);
		Grid panel = new Grid();
		panel.add(new MinecraftWidget(widget));

		panel.clear();

		assertTrue(screen.children().contains(widget));

		screen.clearTestWidgets();
		assertFalse(screen.children().contains(widget));
	}

	@Test
	void measuresAndAppliesArrangedBoundsToNativeWidget() {
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).bounds(1, 2, 80, 20).build();
		MinecraftWidget element = new MinecraftWidget(widget);

		element.measure(new Size(200.0, 100.0));
		element.arrange(new Rect(10.0, 15.0, 120.0, 30.0));

		assertEquals(80.0, element.getDesiredSize().getWidth());
		assertEquals(20.0, element.getDesiredSize().getHeight());
		assertEquals(10, widget.getX());
		assertEquals(15, widget.getY());
		assertEquals(120, widget.getWidth());
		assertEquals(30, widget.getHeight());
	}

	@Test
	void adapterVisibilityStaysInSyncWithNativeWidget() {
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build();
		MinecraftWidget element = new MinecraftWidget(widget);

		assertSame(element, element.setVisible(false));

		assertFalse(element.isVisible());
		assertFalse(widget.visible);

		widget.visible = true;
		assertFalse(element.isVisible());

		assertSame(element, element.setVisible(true));
		assertTrue(element.isVisible());
		assertTrue(widget.visible);
	}

	@Test
	void layoutScaleIsRejectedBecauseItWouldMoveVisualAndInputBoundsApart() {
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build();
		MinecraftWidget element = new MinecraftWidget(widget);

		IllegalStateException exception = assertThrows(
				IllegalStateException.class,
				() -> element.setLayoutScale(2.0, 2.0)
		);

		assertTrue(exception.getMessage().contains("native input"));
	}

	@Test
	void renderTransformIsRejectedBecauseItWouldMoveVisualAndInputBoundsApart() {
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build();
		MinecraftWidget element = new MinecraftWidget(widget);

		IllegalStateException exception = assertThrows(
				IllegalStateException.class,
				() -> element.setRenderTransform(new RenderTransform(4.0, 5.0, 1.0, 1.0, 30.0))
		);

		assertTrue(exception.getMessage().contains("native input"));
	}

	@Test
	void nativeWidgetTransformRestrictionsApplyThroughFrameworkElementApi() {
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build();
		FrameworkElement<?> element = new MinecraftWidget(widget);

		assertThrows(IllegalStateException.class, () -> element.setLayoutScale(2.0, 1.0));
		assertThrows(
				IllegalStateException.class,
				() -> element.setRenderTransform(new RenderTransform(1.0, 0.0, 1.0, 1.0, 0.0))
		);
		assertSame(element, element.setLayoutScale(1.0, 1.0));
		assertSame(element, element.setRenderTransform(RenderTransform.IDENTITY));
		assertSame(element, element.setRenderTransformOrigin(0.5, 0.5));
	}

	@Test
	void panelsCannotTransformNativeWidgetDescendantsThroughInheritedApi() {
		Grid grid = new Grid();
		grid.add(new MinecraftWidget(Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build()));
		FrameworkElement<?> element = grid;

		assertThrows(IllegalStateException.class, () -> element.setLayoutScale(2.0, 1.0));
		assertThrows(IllegalStateException.class, () -> element.setLayoutScale(1.0, 2.0));
		assertThrows(
				IllegalStateException.class,
				() -> element.setRenderTransform(new RenderTransform(0.0, 0.0, 2.0, 2.0, 0.0))
		);
		assertEquals(1.0, grid.getLayoutScaleX());
		assertEquals(1.0, grid.getLayoutScaleY());
		assertEquals(RenderTransform.IDENTITY, grid.getRenderTransform());
	}

	@Test
	void transformedPanelRejectsDirectAndNestedNativeWidgetInsertion() {
		Grid scaledPanel = new Grid().setLayoutScale(2.0, 1.0);
		assertThrows(
				IllegalArgumentException.class,
				() -> scaledPanel.add(new MinecraftWidget(Button.builder(Component.literal("Direct"), button -> {
				}).size(80, 20).build()))
		);

		Grid transformedAncestor = new Grid().setRenderTransform(
				new RenderTransform(4.0, 0.0, 1.0, 1.0, 0.0)
		);
		Grid nestedPanel = new Grid();
		nestedPanel.add(new MinecraftWidget(Button.builder(Component.literal("Nested"), button -> {
		}).size(80, 20).build()));
		assertThrows(IllegalArgumentException.class, () -> transformedAncestor.add(nestedPanel));
	}

	@Test
	void nativeHitboxMatchesRoundedArrangedBoundsWithoutClipping() {
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build();
		MinecraftWidget element = new MinecraftWidget(widget);

		element.arrange(new Rect(10.6, 15.2, 30.6, 20.6));

		assertEquals(11, widget.getX());
		assertEquals(15, widget.getY());
		assertEquals(30, widget.getWidth());
		assertEquals(21, widget.getHeight());
		assertTrue(widget.isMouseOver(11.0, 15.0));
		assertTrue(widget.isMouseOver(40.0, 35.0));
		assertFalse(widget.isMouseOver(41.0, 36.0));
	}

	@Test
	void nestedWidgetTracksCoordinatesAndSizeAcrossLayoutPasses() {
		Grid root = new Grid();
		Grid nested = new Grid()
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMargin(new Thickness(5.0));
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(30, 10).build();
		MinecraftWidget element = new MinecraftWidget(widget)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH);
		nested.add(element);
		root.add(nested);

		root.measure(new Size(120.0, 80.0));
		root.arrange(new Rect(0.0, 0.0, 120.0, 80.0));

		assertEquals(5, widget.getX());
		assertEquals(5, widget.getY());
		assertEquals(110, widget.getWidth());
		assertEquals(70, widget.getHeight());
		assertTrue(widget.isMouseOver(6.0, 6.0));

		root.measure(new Size(160.0, 100.0));
		root.arrange(new Rect(0.0, 0.0, 160.0, 100.0));

		assertEquals(5, widget.getX());
		assertEquals(5, widget.getY());
		assertEquals(150, widget.getWidth());
		assertEquals(90, widget.getHeight());
		assertTrue(widget.isMouseOver(154.0, 94.0));
	}

	@Test
	void nativeWidgetUsesNestedStackPanelPositionAndSize() {
		Grid root = new Grid();
		StackPanel stack = new StackPanel()
				.setSpacing(5.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMargin(new Thickness(5.0, 6.0, 7.0, 8.0));
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).size(80, 20).build();
		stack.add(new Rectangle(10.0, 7.0, 0xFFFFFFFF));
		stack.add(new MinecraftWidget(widget));
		root.add(stack);

		root.measure(new Size(100.0, 80.0));
		root.arrange(new Rect(0.0, 0.0, 100.0, 80.0));

		assertEquals(5, widget.getX());
		assertEquals(18, widget.getY());
		assertEquals(80, widget.getWidth());
		assertEquals(20, widget.getHeight());
	}

	@Test
	void nativeWidgetOverflowRemainsUnclippedOutsideViewport() {
		Grid grid = new Grid();
		Button widget = Button.builder(Component.literal("Overflow"), button -> {
		}).size(80, 30).build();
		grid.add(new MinecraftWidget(widget)
				.setHorizontalAlignment(HorizontalAlignment.CENTER)
				.setVerticalAlignment(VerticalAlignment.BOTTOM));

		grid.measure(new Size(40.0, 20.0));
		grid.arrange(new Rect(0.0, 0.0, 40.0, 20.0));

		assertEquals(-20, widget.getX());
		assertEquals(-10, widget.getY());
		assertEquals(80, widget.getWidth());
		assertEquals(30, widget.getHeight());
		assertTrue(widget.isMouseOver(50.0, 0.0));
		assertFalse(widget.isMouseOver(60.0, 0.0));
		assertTrue(widget.isMouseOver(0.0, 19.0));
		assertFalse(widget.isMouseOver(0.0, 20.0));
	}

	@Test
	void nativeWidgetHitboxReflectsMinimumAndMaximumSizeConstraints() {
		Grid minGrid = new Grid();
		Button minWidget = Button.builder(Component.literal("Minimum"), button -> {
		}).size(80, 20).build();
		minGrid.add(new MinecraftWidget(minWidget)
				.setMinSize(100.0, 30.0)
				.setHorizontalAlignment(HorizontalAlignment.CENTER)
				.setVerticalAlignment(VerticalAlignment.CENTER));

		minGrid.measure(new Size(200.0, 100.0));
		minGrid.arrange(new Rect(10.0, 20.0, 200.0, 100.0));

		assertEquals(60, minWidget.getX());
		assertEquals(55, minWidget.getY());
		assertEquals(100, minWidget.getWidth());
		assertEquals(30, minWidget.getHeight());

		Grid maxGrid = new Grid();
		Button maxWidget = Button.builder(Component.literal("Maximum"), button -> {
		}).size(100, 40).build();
		maxGrid.add(new MinecraftWidget(maxWidget)
				.setMaxSize(60.0, 25.0)
				.setHorizontalAlignment(HorizontalAlignment.CENTER)
				.setVerticalAlignment(VerticalAlignment.CENTER));

		maxGrid.measure(new Size(201.0, 101.0));
		maxGrid.arrange(new Rect(10.0, 20.0, 201.0, 101.0));

		assertEquals(81, maxWidget.getX());
		assertEquals(58, maxWidget.getY());
		assertEquals(60, maxWidget.getWidth());
		assertEquals(25, maxWidget.getHeight());
	}

	@Test
	void minimumConstrainedWidgetShrinksToAvailableStretchSlot() {
		Grid grid = new Grid();
		Button widget = Button.builder(Component.literal("Constrained"), button -> {
		}).size(20, 10).build();
		grid.add(new MinecraftWidget(widget)
				.setMinSize(100.0, 40.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH));

		grid.measure(new Size(40.0, 15.0));
		grid.arrange(new Rect(7.0, 9.0, 40.0, 15.0));

		assertEquals(7, widget.getX());
		assertEquals(9, widget.getY());
		assertEquals(40, widget.getWidth());
		assertEquals(15, widget.getHeight());
	}

	@Test
	void hiddenFocusedNativeWidgetRejectsInputAndResumesWithFocusWhenShown() {
		EditBox widget = new EditBox(testFont(), Component.literal("Test"));
		widget.setEditable(false);
		widget.setFocused(true);
		MinecraftWidget element = new MinecraftWidget(widget);
		KeyEvent backspace = new KeyEvent(0, 8, 0);

		element.setVisible(false);

		assertFalse(element.isVisible());
		assertFalse(widget.isActive());
		assertFalse(widget.keyPressed(backspace));
		assertEquals(0, widget.getCursorPosition());
		assertTrue(widget.isFocused());

		element.setVisible(true);

		assertTrue(element.isVisible());
		assertTrue(widget.isActive());
		assertTrue(widget.keyPressed(backspace));
		assertEquals(0, widget.getCursorPosition());
		assertTrue(widget.isFocused());
	}

	@Test
	void hiddenScreenRegisteredEditBoxRejectsDispatchedInputAndResumesWithFocus() {
		WidgetTestScreen screen = new WidgetTestScreen();
		RecordingInputWidget widget = new RecordingInputWidget();
		MinecraftWidget element = new MinecraftWidget(widget);
		screen.addTestWidget(widget);
		screen.setFocused(widget);
		KeyEvent backspace = new KeyEvent(0, 8, 0);
		MouseButtonEvent click = new MouseButtonEvent(20.0, 15.0, new MouseButtonInfo(0, 0));

		element.setVisible(false);

		assertFalse(screen.mouseClicked(click, false));
		assertFalse(screen.keyPressed(backspace));
		assertEquals(0, widget.mouseClicks);
		assertEquals(0, widget.keyPresses);
		assertSame(widget, screen.getFocused());
		assertTrue(widget.isFocused());

		element.setVisible(true);

		assertTrue(screen.keyPressed(backspace));
		assertTrue(screen.mouseClicked(click, false));
		assertEquals(1, widget.keyPresses);
		assertEquals(1, widget.mouseClicks);
		assertSame(widget, screen.getFocused());
		assertTrue(widget.isFocused());
	}

	@Test
	void hiddenNativeButtonRejectsMouseInput() {
		Button widget = Button.builder(Component.literal("Test"), button -> {
		}).bounds(10, 10, 40, 20).build();
		MinecraftWidget element = new MinecraftWidget(widget);
		element.setVisible(false);

		assertFalse(widget.isMouseOver(20.0, 20.0));
		assertFalse(widget.mouseClicked(
				new MouseButtonEvent(
						20.0,
						20.0,
						new MouseButtonInfo(0, 0)
				),
				false
		));
	}

	private static final class WidgetTestScreen extends Screen {
		private WidgetTestScreen() {
			super(null, testFont(), Component.literal("Widget test"));
		}

		private <T extends GuiEventListener & NarratableEntry> void addTestWidget(T widget) {
			addWidget(widget);
		}

		private void removeTestWidget(GuiEventListener widget) {
			removeWidget(widget);
		}

		private void clearTestWidgets() {
			clearWidgets();
		}
	}

	private static final class WidgetLifecycleScreen extends Screen {
		private Grid grid;
		private MinecraftWidget widgetElement;
		private boolean wasAdded;
		private boolean wasRemoved;
		private boolean wasClosed;

		private WidgetLifecycleScreen() {
			super(null, testFont(), Component.literal("Widget lifecycle test"));
			width = 300;
			height = 100;
		}

		@Override
		protected void init() {
			grid = new Grid();
			Button button = Button.builder(Component.literal("Lifecycle"), buttonWidget -> {
			}).size(80, 20).build();
			addWidget(button);
			widgetElement = new MinecraftWidget(button)
					.setHorizontalAlignment(HorizontalAlignment.STRETCH)
					.setVerticalAlignment(VerticalAlignment.STRETCH);
			grid.add(widgetElement);
			layoutGrid();
		}

		private void initializeForTest() {
			clearWidgets();
			init();
		}

		private void layoutGrid() {
			grid.measure(new Size(width, height));
			grid.arrange(new Rect(0.0, 0.0, width, height));
		}

		private boolean hasWidget() {
			return getNativeWidget() != null;
		}

		private Button getNativeWidget() {
			return (Button) widgetElement.getWidget();
		}

		private boolean gridContainsWidget() {
			return grid.getChildren().contains(widgetElement);
		}

		private void removeFromScreen() {
			removed();
		}

		private void addToScreen() {
			added();
		}

		private void closeForTest() {
			onClose();
		}

		@Override
		public void removed() {
			wasRemoved = true;
			clearWidgets();
		}

		@Override
		public void added() {
			wasAdded = true;
		}

		@Override
		public void onClose() {
			wasClosed = true;
		}

		@Override
		protected void setInitialFocus() {
		}
	}

	private static final class RecordingInputWidget extends AbstractWidget {
		private int mouseClicks;
		private int keyPresses;

		private RecordingInputWidget() {
			super(10, 10, 100, 20, Component.literal("Input test"));
		}

		@Override
		protected void extractWidgetRenderState(
				GuiGraphicsExtractor graphics,
				int mouseX,
				int mouseY,
				float partialTick
		) {
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			if (!isActive() || !isMouseOver(event.x(), event.y())) {
				return false;
			}
			mouseClicks++;
			return true;
		}

		@Override
		public boolean keyPressed(KeyEvent event) {
			if (!isActive()) {
				return false;
			}
			keyPresses++;
			return true;
		}
	}

	private static Font testFont() {
		return new Font(new Font.Provider() {
			@Override
			public net.minecraft.client.gui.GlyphSource glyphs(net.minecraft.network.chat.FontDescription description) {
				return null;
			}

			@Override
			public net.minecraft.client.gui.font.glyphs.EffectGlyph effect() {
				return null;
			}
		});
	}
}
