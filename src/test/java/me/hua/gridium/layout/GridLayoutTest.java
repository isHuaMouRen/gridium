package me.hua.gridium.layout;

import me.hua.gridium.controls.Rectangle;
import me.hua.gridium.core.HorizontalAlignment;
import me.hua.gridium.core.Rect;
import me.hua.gridium.core.Size;
import me.hua.gridium.core.Thickness;
import me.hua.gridium.core.UIElement;
import me.hua.gridium.core.VerticalAlignment;
import me.hua.gridium.testutil.FixedElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GridLayoutTest {
	@Test
	void rectangleSizeUpdatesAreUsedByTheNextLayoutPass() {
		Grid grid = new Grid();
		Rectangle rectangle = new Rectangle(80.0, 4.0, 0xFF00FF00)
				.setHorizontalAlignment(HorizontalAlignment.LEFT)
				.setVerticalAlignment(VerticalAlignment.BOTTOM);
		grid.add(rectangle);

		layout(grid, new Rect(0.0, 0.0, 320.0, 240.0));
		assertBounds(rectangle, new Rect(0.0, 236.0, 80.0, 4.0));

		rectangle.setWidth(125.0);
		layout(grid, new Rect(0.0, 0.0, 320.0, 240.0));

		assertEquals(125.0, rectangle.getDesiredSize().getWidth());
		assertBounds(rectangle, new Rect(0.0, 236.0, 125.0, 4.0));
	}

	@Test
	void defaultAlignmentPlacesChildAtTopLeft() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(20.0, 10.0);
		grid.add(child);

		layout(grid, new Rect(7.0, 11.0, 100.0, 80.0));

		assertBounds(child, new Rect(7.0, 11.0, 20.0, 10.0));
	}

	@Test
	void centerAndBottomAlignmentUseAvailableArea() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(20.0, 10.0)
				.setHorizontalAlignment(HorizontalAlignment.CENTER)
				.setVerticalAlignment(VerticalAlignment.BOTTOM);
		grid.add(child);

		layout(grid, new Rect(7.0, 11.0, 100.0, 80.0));

		assertBounds(child, new Rect(47.0, 81.0, 20.0, 10.0));
	}

	@Test
	void rightAndCenterAlignmentUseAvailableArea() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(20.0, 10.0)
				.setHorizontalAlignment(HorizontalAlignment.RIGHT)
				.setVerticalAlignment(VerticalAlignment.CENTER);
		grid.add(child);

		layout(grid, new Rect(7.0, 11.0, 100.0, 80.0));

		assertBounds(child, new Rect(87.0, 46.0, 20.0, 10.0));
	}

	@Test
	void stretchFillsAvailableAreaAfterMargins() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(20.0, 10.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMargin(new Thickness(3.0, 4.0, 5.0, 6.0));
		grid.add(child);

		layout(grid, new Rect(10.0, 20.0, 100.0, 80.0));

		assertBounds(child, new Rect(13.0, 24.0, 92.0, 70.0));
	}

	@Test
	void stretchRespectsMinimumAndMaximumSize() {
		Grid grid = new Grid();
		FixedElement constrained = new FixedElement(120.0, 100.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMinSize(40.0, 30.0)
				.setMaxSize(80.0, 60.0);
		grid.add(constrained);

		layout(grid, new Rect(10.0, 20.0, 200.0, 150.0));

		assertBounds(constrained, new Rect(10.0, 20.0, 80.0, 60.0));
	}

	@Test
	void stretchClampsToAvailableSlotWhenItIsSmallerThanMinimum() {
		Grid grid = new Grid();
		FixedElement constrained = new FixedElement(10.0, 5.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMinSize(40.0, 30.0);
		grid.add(constrained);

		layout(grid, new Rect(10.0, 20.0, 12.0, 8.0));

		assertEquals(40.0, constrained.getDesiredSize().getWidth());
		assertEquals(30.0, constrained.getDesiredSize().getHeight());
		assertBounds(constrained, new Rect(10.0, 20.0, 12.0, 8.0));
	}

	@Test
	void nonStretchChildKeepsDesiredSizeWhenItOverflowsAvailableArea() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(120.0, 100.0)
				.setHorizontalAlignment(HorizontalAlignment.CENTER)
				.setVerticalAlignment(VerticalAlignment.BOTTOM);
		grid.add(child);

		layout(grid, new Rect(10.0, 20.0, 100.0, 80.0));

		assertBounds(child, new Rect(0.0, 0.0, 120.0, 100.0));
	}

	@Test
	void childKeepsDesiredSizeInANarrowViewport() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(30.0, 20.0)
				.setHorizontalAlignment(HorizontalAlignment.CENTER)
				.setVerticalAlignment(VerticalAlignment.CENTER);
		grid.add(child);

		layout(grid, new Rect(0.0, 0.0, 12.0, 8.0));

		assertBounds(child, new Rect(-9.0, -6.0, 30.0, 20.0));
	}

	@Test
	void stretchChildCollapsesToZeroSizeInAZeroSizedViewport() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(30.0, 20.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH);
		grid.add(child);

		layout(grid, new Rect(7.0, 9.0, 0.0, 0.0));

		assertEquals(30.0, child.getDesiredSize().getWidth());
		assertEquals(20.0, child.getDesiredSize().getHeight());
		assertBounds(child, new Rect(7.0, 9.0, 0.0, 0.0));
	}

	@Test
	void marginsLargerThanTheAvailableAreaProduceZeroSizedContent() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(10.0, 5.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMargin(new Thickness(100.0, 75.0, 100.0, 75.0));
		grid.add(child);

		grid.measure(new Size(20.0, 10.0));
		grid.arrange(new Rect(0.0, 0.0, 20.0, 10.0));

		assertEquals(210.0, child.getDesiredSize().getWidth());
		assertEquals(155.0, child.getDesiredSize().getHeight());
		assertBounds(child, new Rect(100.0, 75.0, 0.0, 0.0));
	}

	@Test
	void childMeasurementUsesAvailableSize() {
		Grid grid = new Grid();
		FixedElement child = new FixedElement(20.0, 10.0)
				.setMargin(new Thickness(2.0, 3.0, 4.0, 5.0));
		grid.add(child);

		grid.measure(new Size(100.0, 80.0));

		assertEquals(94.0, child.getLastAvailableSize().getWidth());
		assertEquals(72.0, child.getLastAvailableSize().getHeight());
		assertEquals(26.0, child.getDesiredSize().getWidth());
		assertEquals(18.0, child.getDesiredSize().getHeight());
		assertEquals(26.0, grid.getDesiredSize().getWidth());
		assertEquals(18.0, grid.getDesiredSize().getHeight());
	}

	@Test
	void nestedGridMarginOffsetsItsChildrenAsAGroup() {
		Grid root = new Grid();
		Grid childGrid = new Grid().setMargin(new Thickness(10.0, 20.0, 30.0, 40.0));
		FixedElement firstChild = new FixedElement(12.0, 6.0)
				.setMargin(new Thickness(1.0, 2.0, 3.0, 4.0));
		FixedElement secondChild = new FixedElement(8.0, 4.0);
		childGrid.add(firstChild);
		childGrid.add(secondChild);
		root.add(childGrid);

		root.measure(new Size(200.0, 120.0));
		root.arrange(new Rect(5.0, 7.0, 200.0, 120.0));

		assertEquals(56.0, childGrid.getDesiredSize().getWidth());
		assertEquals(72.0, childGrid.getDesiredSize().getHeight());
		assertEquals(15.0, childGrid.getBounds().getX());
		assertEquals(27.0, childGrid.getBounds().getY());
		assertEquals(16.0, childGrid.getBounds().getWidth());
		assertEquals(12.0, childGrid.getBounds().getHeight());
		assertBounds(firstChild, new Rect(16.0, 29.0, 12.0, 6.0));
		assertBounds(secondChild, new Rect(15.0, 27.0, 8.0, 4.0));
	}

	@Test
	void nestedGridMarginsReduceAvailableSizeForItsChildren() {
		Grid root = new Grid();
		Grid childGrid = new Grid().setMargin(new Thickness(10.0, 20.0, 30.0, 40.0));
		FixedElement child = new FixedElement(12.0, 6.0)
				.setMargin(new Thickness(1.0, 2.0, 3.0, 4.0));
		childGrid.add(child);
		root.add(childGrid);

		root.measure(new Size(200.0, 120.0));

		assertEquals(156.0, child.getLastAvailableSize().getWidth());
		assertEquals(54.0, child.getLastAvailableSize().getHeight());
		assertEquals(56.0, root.getDesiredSize().getWidth());
		assertEquals(72.0, root.getDesiredSize().getHeight());
	}

	@Test
	void stretchedScaledNestedGridMeasuresAndArrangesWithinItsMarginAdjustedSlot() {
		Grid root = new Grid();
		Grid nestedGrid = new Grid()
				.setLayoutScale(2.0, 2.0)
				.setHorizontalAlignment(HorizontalAlignment.STRETCH)
				.setVerticalAlignment(VerticalAlignment.STRETCH)
				.setMargin(new Thickness(5.0, 3.0, 7.0, 9.0));
		FixedElement child = new FixedElement(12.0, 8.0)
				.setHorizontalAlignment(HorizontalAlignment.RIGHT)
				.setVerticalAlignment(VerticalAlignment.BOTTOM)
				.setMargin(new Thickness(2.0, 1.0, 4.0, 3.0));
		nestedGrid.add(child);
		root.add(nestedGrid);

		root.measure(new Size(120.0, 80.0));

		assertEquals(48.0, nestedGrid.getDesiredSize().getWidth());
		assertEquals(36.0, nestedGrid.getDesiredSize().getHeight());
		assertEquals(48.0, child.getLastAvailableSize().getWidth());
		assertEquals(30.0, child.getLastAvailableSize().getHeight());
		assertEquals(48.0, root.getDesiredSize().getWidth());
		assertEquals(36.0, root.getDesiredSize().getHeight());

		root.arrange(new Rect(5.0, 7.0, 120.0, 80.0));

		assertBounds(nestedGrid, new Rect(10.0, 10.0, 54.0, 34.0));
		assertEquals(108.0, nestedGrid.getActualWidth());
		assertEquals(68.0, nestedGrid.getActualHeight());
		assertBounds(child, new Rect(48.0, 33.0, 12.0, 8.0));
	}

	private static void layout(Grid grid, Rect bounds) {
		grid.measure(bounds.getSize());
		grid.arrange(bounds);
	}

	private static void assertBounds(UIElement element, Rect expected) {
		assertEquals(expected.getX(), element.getBounds().getX());
		assertEquals(expected.getY(), element.getBounds().getY());
		assertEquals(expected.getWidth(), element.getBounds().getWidth());
		assertEquals(expected.getHeight(), element.getBounds().getHeight());
	}
}
