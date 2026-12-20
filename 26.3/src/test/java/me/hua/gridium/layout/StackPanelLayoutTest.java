package me.hua.gridium.layout;

import me.hua.gridium.controls.GridTooltip;
import me.hua.gridium.core.*;
import me.hua.gridium.testutil.FixedElement;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackPanelLayoutTest {
	@Test
	void horizontalStackMeasuresAndArrangesChildrenInOrderWithSpacing() {
		StackPanel panel = new StackPanel(StackOrientation.HORIZONTAL).setSpacing(5.0);
		FixedElement first = new FixedElement(20.0, 10.0);
		FixedElement second = new FixedElement(30.0, 15.0);
		panel.add(first);
		panel.add(second);

		panel.measure(new Size(200.0, 100.0));
		panel.arrange(new Rect(10.0, 20.0, 100.0, 40.0));

		assertSize(panel.getDesiredSize(), new Size(55.0, 15.0));
		assertBounds(first, new Rect(10.0, 20.0, 20.0, 10.0));
		assertBounds(second, new Rect(35.0, 20.0, 30.0, 15.0));
	}

	@Test
	void horizontalStackKeepsDesiredSizesAndSpacingWhenItOverflows() {
		StackPanel panel = new StackPanel(StackOrientation.HORIZONTAL).setSpacing(5.0);
		FixedElement first = new FixedElement(60.0, 10.0);
		FixedElement second = new FixedElement(50.0, 10.0);
		panel.add(first);
		panel.add(second);

		panel.measure(new Size(100.0, 30.0));
		panel.arrange(new Rect(10.0, 20.0, 100.0, 30.0));

		assertSize(panel.getDesiredSize(), new Size(115.0, 10.0));
		assertBounds(first, new Rect(10.0, 20.0, 60.0, 10.0));
		assertBounds(second, new Rect(75.0, 20.0, 50.0, 10.0));
	}

	@Test
	void verticalStackMeasuresChildrenAndAppliesCrossAxisAlignment() {
		StackPanel panel = new StackPanel().setSpacing(3.0);
		FixedElement first = new FixedElement(20.0, 10.0)
				.setHorizontalAlignment(HorizontalAlignment.CENTER);
		FixedElement second = new FixedElement(30.0, 15.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH);
		panel.add(first);
		panel.add(second);

		panel.measure(new Size(100.0, 200.0));
		panel.arrange(new Rect(5.0, 7.0, 50.0, 100.0));

		assertSize(panel.getDesiredSize(), new Size(30.0, 28.0));
		assertBounds(first, new Rect(20.0, 7.0, 20.0, 10.0));
		assertBounds(second, new Rect(5.0, 20.0, 50.0, 15.0));
	}

	@Test
	void spacingIsAddedBetweenVisibleChildrenAndMarginsAndScaleArePreserved() {
		StackPanel panel = new StackPanel(StackOrientation.HORIZONTAL).setSpacing(2.0);
		FixedElement first = new FixedElement(10.0, 4.0)
				.setMargin(new Thickness(1.0, 2.0, 3.0, 4.0))
				.setLayoutScale(2.0, 3.0);
		FixedElement hidden = new FixedElement(80.0, 8.0);
		hidden.setVisible(false);
		FixedElement last = new FixedElement(5.0, 6.0);
		panel.add(first);
		panel.add(hidden);
		panel.add(last);

		panel.measure(new Size(200.0, 100.0));
		panel.arrange(new Rect(0.0, 0.0, 100.0, 30.0));

		assertSize(panel.getDesiredSize(), new Size(31.0, 18.0));
		assertBounds(first, new Rect(1.0, 2.0, 10.0, 4.0));
		assertBounds(hidden, Rect.EMPTY);
		assertBounds(last, new Rect(26.0, 0.0, 5.0, 6.0));
	}

	@Test
	void hiddenChildrenDoNotConsumeSpacing() {
		StackPanel panel = new StackPanel(StackOrientation.VERTICAL).setSpacing(4.0);
		FixedElement first = new FixedElement(10.0, 8.0);
		FixedElement hidden = new FixedElement(20.0, 40.0);
		hidden.setVisible(false);
		FixedElement last = new FixedElement(12.0, 6.0);
		panel.add(first);
		panel.add(hidden);
		panel.add(last);

		panel.measure(new Size(100.0, 100.0));
		panel.arrange(new Rect(0.0, 0.0, 100.0, 50.0));

		assertSize(panel.getDesiredSize(), new Size(12.0, 18.0));
		assertBounds(first, new Rect(0.0, 0.0, 10.0, 8.0));
		assertBounds(hidden, Rect.EMPTY);
		assertBounds(last, new Rect(0.0, 12.0, 12.0, 6.0));
	}

	@Test
	void zeroSizedVisibleChildStillSeparatesStackedChildrenBySpacing() {
		StackPanel panel = new StackPanel(StackOrientation.VERTICAL).setSpacing(4.0);
		FixedElement zeroSized = new FixedElement(0.0, 0.0);
		FixedElement next = new FixedElement(10.0, 5.0);
		panel.add(zeroSized);
		panel.add(next);

		panel.measure(new Size(0.0, 0.0));
		panel.arrange(new Rect(2.0, 3.0, 0.0, 0.0));

		assertSize(panel.getDesiredSize(), new Size(10.0, 9.0));
		assertBounds(zeroSized, new Rect(2.0, 3.0, 0.0, 0.0));
		assertBounds(next, new Rect(2.0, 7.0, 10.0, 5.0));
	}

	@Test
	void largeStackPreservesVisibleOrderAndMixedCrossAxisAlignment() {
		StackPanel panel = new StackPanel().setSpacing(1.5);
		List<FixedElement> children = new ArrayList<>();
		for (int index = 0; index < 100; index++) {
			FixedElement child = new FixedElement(2.0, 3.0);
			if (index % 3 == 0) {
				child.setVisible(false);
			} else if (index == 1) {
				child.setHorizontalAlignment(HorizontalAlignment.CENTER);
			} else if (index == 2) {
				child.setHorizontalAlignment(HorizontalAlignment.STRETCH);
			}
			children.add(child);
			panel.add(child);
		}

		panel.measure(new Size(10.0, 1000.0));
		panel.arrange(new Rect(0.0, 0.0, 10.0, 1000.0));

		assertSize(panel.getDesiredSize(), new Size(2.0, 295.5));
		assertBounds(children.get(0), Rect.EMPTY);
		assertBounds(children.get(1), new Rect(4.0, 0.0, 2.0, 3.0));
		assertBounds(children.get(2), new Rect(0.0, 4.5, 10.0, 3.0));
		assertBounds(children.get(98), new Rect(0.0, 292.5, 2.0, 3.0));
		assertBounds(children.get(99), Rect.EMPTY);
	}

	@Test
	void addingAndRemovingChildrenUpdatesTheNextLayoutPass() {
		StackPanel panel = new StackPanel(StackOrientation.VERTICAL).setSpacing(2.0);
		FixedElement first = new FixedElement(10.0, 5.0);
		FixedElement second = new FixedElement(20.0, 7.0);
		panel.add(first);

		panel.measure(new Size(100.0, 100.0));
		panel.arrange(new Rect(0.0, 0.0, 100.0, 100.0));
		assertSize(panel.getDesiredSize(), new Size(10.0, 5.0));

		panel.add(second);
		panel.measure(new Size(100.0, 100.0));
		panel.arrange(new Rect(0.0, 0.0, 100.0, 100.0));
		assertSize(panel.getDesiredSize(), new Size(20.0, 14.0));
		assertBounds(second, new Rect(0.0, 7.0, 20.0, 7.0));

		assertTrue(panel.remove(first));
		panel.measure(new Size(100.0, 100.0));
		panel.arrange(new Rect(0.0, 0.0, 100.0, 100.0));
		assertSize(panel.getDesiredSize(), new Size(20.0, 7.0));
		assertBounds(second, new Rect(0.0, 0.0, 20.0, 7.0));
		assertFalse(panel.remove(first));
	}

	@Test
	void panelMutationsSupportFluentUseAndClear() {
		StackPanel panel = new StackPanel();
		FixedElement first = new FixedElement(10.0, 5.0);
		FixedElement second = new FixedElement(20.0, 7.0);

		assertSame(panel, panel.add(first));
		assertSame(panel, first.getParent());
		assertSame(panel, panel.add(second).setSpacing(2.0));

		assertSame(panel, panel.clear());
		assertEquals(0, panel.getChildren().size());
		assertNull(first.getParent());
		assertNull(second.getParent());
	}

	@Test
	void anElementCannotBeOwnedByMoreThanOnePanel() {
		Grid firstPanel = new Grid();
		StackPanel secondPanel = new StackPanel();
		FixedElement child = new FixedElement(10.0, 5.0);
		firstPanel.add(child);

		assertThrows(IllegalArgumentException.class, () -> secondPanel.add(child));
		assertSame(firstPanel, child.getParent());
		assertTrue(firstPanel.remove(child));
		assertNull(child.getParent());
		assertSame(secondPanel, secondPanel.add(child));
		assertSame(secondPanel, child.getParent());
	}

	@Test
	void parentMutationIsNotExposedAsPublicApi() {
		assertThrows(
				NoSuchMethodException.class,
				() -> UIElement.class.getMethod("setParent", UIElement.class)
		);
	}

	@Test
	void nestedGridAndStackPanelArrangeChildren() {
		Grid root = new Grid();
		StackPanel stack = new StackPanel(StackOrientation.VERTICAL).setSpacing(2.0);
		FixedElement first = new FixedElement(10.0, 5.0);
		FixedElement second = new FixedElement(12.0, 7.0);
		stack.add(first);
		stack.add(second);
		root.add(stack);

		root.measure(new Size(100.0, 100.0));
		root.arrange(new Rect(3.0, 4.0, 100.0, 100.0));

		assertBounds(first, new Rect(3.0, 4.0, 10.0, 5.0));
		assertBounds(second, new Rect(3.0, 11.0, 12.0, 7.0));
	}

	@Test
	void stretchedNestedStackPanelAlignsAndStretchesChildrenWithinMargins() {
		Grid root = new Grid();
		StackPanel stack = new StackPanel()
				.setSpacing(3.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMargin(new Thickness(5.0, 4.0, 15.0, 6.0));
		FixedElement rightAligned = new FixedElement(20.0, 10.0)
				.setHorizontalAlignment(HorizontalAlignment.RIGHT);
		FixedElement stretched = new FixedElement(12.0, 15.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setMargin(new Thickness(2.0, 0.0, 4.0, 0.0));
		stack.add(rightAligned);
		stack.add(stretched);
		root.add(stack);

		root.measure(new Size(100.0, 80.0));

		assertSize(stack.getDesiredSize(), new Size(40.0, 38.0));
		assertEquals(74.0, stretched.getLastAvailableSize().getWidth());
		assertEquals(70.0, stretched.getLastAvailableSize().getHeight());

		root.arrange(new Rect(3.0, 4.0, 100.0, 80.0));

		assertBounds(stack, new Rect(8.0, 8.0, 80.0, 70.0));
		assertBounds(rightAligned, new Rect(68.0, 8.0, 20.0, 10.0));
		assertBounds(stretched, new Rect(10.0, 21.0, 74.0, 15.0));
	}

	@Test
	void mixedPanelsRejectCyclesInEitherNestingOrder() {
		Grid grid = new Grid();
		StackPanel stack = new StackPanel();
		grid.add(stack);
		IllegalArgumentException cycleException = assertThrows(
				IllegalArgumentException.class,
				() -> stack.add(grid)
		);
		assertTrue(cycleException.getMessage().contains("create a cycle"));

		Grid otherGrid = new Grid();
		StackPanel otherStack = new StackPanel();
		otherStack.add(otherGrid);
		assertThrows(IllegalArgumentException.class, () -> otherGrid.add(otherStack));
		assertThrows(IllegalArgumentException.class, () -> otherStack.add(otherStack));
	}

	@Test
	void tooltipCanBeFoundThroughMixedNestedPanels() {
		Grid root = new Grid();
		StackPanel stack = new StackPanel();
		Grid nestedGrid = new Grid();
		GridTooltip tooltip = new GridTooltip(testFont(), Component.literal("Nested tooltip"));
		FixedElement child = new FixedElement(20.0, 10.0).setTooltip(tooltip);
		nestedGrid.add(child);
		stack.add(nestedGrid);
		root.add(stack);
		root.measure(new Size(100.0, 100.0));
		root.arrange(new Rect(0.0, 0.0, 100.0, 100.0));

		assertSame(tooltip, root.findTooltipAt(5.0, 5.0));
	}

	@Test
	void tooltipCanBeFoundOutsideAnAncestorPanelBoundsWhenItsChildOverflows() {
		Grid root = new Grid();
		Grid nestedGrid = new Grid()
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMargin(new Thickness(0.0, 0.0, 50.0, 0.0));
		GridTooltip tooltip = new GridTooltip(testFont(), Component.literal("Overflow tooltip"));
		FixedElement child = new FixedElement(80.0, 10.0).setTooltip(tooltip);
		nestedGrid.add(child);
		root.add(nestedGrid);

		root.measure(new Size(100.0, 50.0));
		root.arrange(new Rect(0.0, 0.0, 100.0, 50.0));

		assertBounds(child, new Rect(0.0, 0.0, 80.0, 10.0));
		assertSame(tooltip, root.findTooltipAt(60.0, 5.0));
	}

	@Test
	void tooltipHitTestingIncludesElementEdgesButExcludesPointsJustOutside() {
		Grid root = new Grid();
		GridTooltip tooltip = new GridTooltip(testFont(), Component.literal("Boundary tooltip"));
		FixedElement child = new FixedElement(10.0, 10.0).setTooltip(tooltip);
		root.add(child);
		root.measure(new Size(10.0, 10.0));
		root.arrange(new Rect(0.0, 0.0, 10.0, 10.0));

		assertSame(tooltip, root.findTooltipAt(0.0, 0.0));
		assertSame(tooltip, root.findTooltipAt(10.0, 10.0));
		assertNull(root.findTooltipAt(10.0001, 5.0));
		assertNull(root.findTooltipAt(5.0, 10.0001));
	}

	@Test
	void spacingMustBeFiniteAndNonNegative() {
		StackPanel panel = new StackPanel();

		assertThrows(IllegalArgumentException.class, () -> panel.setSpacing(-1.0));
		assertThrows(IllegalArgumentException.class, () -> panel.setSpacing(Double.NaN));
		assertThrows(IllegalArgumentException.class, () -> panel.setSpacing(Double.POSITIVE_INFINITY));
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

	private static void assertBounds(UIElement element, Rect expected) {
		assertEquals(expected.getX(), element.getBounds().getX());
		assertEquals(expected.getY(), element.getBounds().getY());
		assertEquals(expected.getWidth(), element.getBounds().getWidth());
		assertEquals(expected.getHeight(), element.getBounds().getHeight());
	}

	private static void assertSize(Size actual, Size expected) {
		assertEquals(expected.getWidth(), actual.getWidth());
		assertEquals(expected.getHeight(), actual.getHeight());
	}
}
