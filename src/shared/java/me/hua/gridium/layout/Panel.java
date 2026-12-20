package me.hua.gridium.layout;

import me.hua.gridium.controls.GridTooltip;
import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.HorizontalAlignment;
import me.hua.gridium.core.Rect;
import me.hua.gridium.core.RenderTransform;
import me.hua.gridium.core.Size;
import me.hua.gridium.core.UIElement;
import me.hua.gridium.core.VerticalAlignment;
import me.hua.gridium.integration.minecraft.MinecraftWidget;
import me.hua.gridium.rendering.GridRenderer;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Base container for layout elements.
 *
 * <p>An element may belong to only one panel at a time. Use {@link #remove(UIElement)} or
 * {@link #clear()} before attaching it elsewhere. Containers do not automatically compress or clip
 * overflowing children. An element retains its desired size unless an alignment or stack axis
 * explicitly changes the arranged size. Removing or clearing layout elements does not unregister
 * native Minecraft Widgets from a host {@code Screen}; widget registration remains owned by the
 * Screen lifecycle. A panel containing a {@link MinecraftWidget} cannot use layout scaling or
 * render transforms, and a transformed panel cannot later receive a native widget.</p>
 */
public abstract class Panel<T extends Panel<T>> extends FrameworkElement<T> {
	private final List<UIElement> children = new ArrayList<>();

	/**
	 * Adds a child and returns this panel for fluent composition.
	 *
	 * @throws NullPointerException if {@code element} is {@code null}
	 * @throws IllegalArgumentException if the element is already owned, is this panel, duplicates
	 *         an existing child, would create a nesting cycle, or contains a native widget being
	 *         attached under a transformed panel
	 */
	public final T add(UIElement element) {
		Objects.requireNonNull(element, "element");
		if (element == this) {
			throw new IllegalArgumentException("A panel cannot contain itself");
		}
		if (element instanceof Panel<?> panel && panel.contains(this)) {
			throw new IllegalArgumentException("Adding this panel would create a cycle");
		}
		if (element.getParent() != null) {
			throw new IllegalArgumentException("An element cannot belong to more than one panel");
		}
		if (children.contains(element)) {
			throw new IllegalArgumentException("An element cannot be added to the same panel twice");
		}
		if (containsMinecraftWidget(element) && hasTransformedAncestor()) {
			throw new IllegalArgumentException(
					"A native Minecraft widget cannot be attached beneath a transformed panel"
			);
		}

		children.add(element);
		setParentInternal(element, this);
		return self();
	}

	/**
	 * Sets layout scaling unless this panel contains a native Minecraft widget.
	 *
	 * @throws IllegalStateException if non-identity scaling would transform a native widget
	 */
	@Override
	public T setLayoutScale(double scaleX, double scaleY) {
		if (isValidScale(scaleX) && isValidScale(scaleY)
				&& (scaleX != 1.0 || scaleY != 1.0)
				&& containsMinecraftWidget(this)) {
			throw new IllegalStateException(
					"A panel containing a native Minecraft widget cannot use layout scaling"
			);
		}
		return super.setLayoutScale(scaleX, scaleY);
	}

	/**
	 * Sets a render transform unless this panel contains a native Minecraft widget.
	 *
	 * @throws IllegalStateException if a non-identity transform would transform a native widget
	 */
	@Override
	public T setRenderTransform(RenderTransform renderTransform) {
		Objects.requireNonNull(renderTransform, "renderTransform");
		if (!renderTransform.isIdentity() && containsMinecraftWidget(this)) {
			throw new IllegalStateException(
					"A panel containing a native Minecraft widget cannot use render transforms"
			);
		}
		return super.setRenderTransform(renderTransform);
	}

	/**
	 * Removes a child and releases its panel ownership.
	 *
	 * @return {@code true} if the element was attached to this panel
	 */
	public final boolean remove(UIElement element) {
		if (!children.remove(element)) {
			return false;
		}
		setParentInternal(element, null);
		return true;
	}

	/** Removes every child and returns this panel for fluent composition. */
	public final T clear() {
		for (UIElement child : children) {
			setParentInternal(child, null);
		}
		children.clear();
		return self();
	}

	/** Returns an immutable snapshot of children in layout and rendering order. */
	public final List<UIElement> getChildren() {
		return List.copyOf(children);
	}

	@Override
	protected final void renderOverride(GridRenderer renderer) {
		for (UIElement child : children) {
			child.render(renderer);
		}
	}

	protected final void arrangeChild(UIElement child, Rect availableRect) {
		if (!child.isVisible()) {
			child.arrange(new Rect(availableRect.getX(), availableRect.getY(), 0.0, 0.0));
			return;
		}

		Size desiredSize = child.getDesiredSize();
		double childWidth = desiredSize.getWidth();
		double childHeight = desiredSize.getHeight();
		double childX = availableRect.getX();
		double childY = availableRect.getY();

		if (child instanceof FrameworkElement<?> frameworkElement) {
			HorizontalAlignment horizontalAlignment = frameworkElement.getHorizontalAlignment();
			VerticalAlignment verticalAlignment = frameworkElement.getVerticalAlignment();

			if (horizontalAlignment == HorizontalAlignment.STRETCH) {
				childWidth = availableRect.getWidth();
			} else if (horizontalAlignment == HorizontalAlignment.CENTER) {
				childX += (availableRect.getWidth() - childWidth) / 2.0;
			} else if (horizontalAlignment == HorizontalAlignment.RIGHT) {
				childX += availableRect.getWidth() - childWidth;
			}

			if (verticalAlignment == VerticalAlignment.STRETCH) {
				childHeight = availableRect.getHeight();
			} else if (verticalAlignment == VerticalAlignment.CENTER) {
				childY += (availableRect.getHeight() - childHeight) / 2.0;
			} else if (verticalAlignment == VerticalAlignment.BOTTOM) {
				childY += availableRect.getHeight() - childHeight;
			}
		}

		child.arrange(new Rect(childX, childY, childWidth, childHeight));
	}

	final @Nullable GridTooltip findTooltipAt(double x, double y) {
		FrameworkElement.LocalPoint localPoint = toLocalPoint(x, y);
		Rect bounds = getBounds();
		if (!isVisible() || localPoint == null) {
			return null;
		}

		for (int i = children.size() - 1; i >= 0; i--) {
			UIElement child = children.get(i);
			if (child instanceof Panel<?> panel) {
				GridTooltip tooltip = panel.findTooltipAt(localPoint.x(), localPoint.y());
				if (tooltip != null) {
					return tooltip;
				}
			} else if (child instanceof FrameworkElement<?> element
					&& element.isVisible()
					&& element.getTooltip() != null
					&& element.containsPoint(localPoint.x(), localPoint.y())) {
				return element.getTooltip();
			}
		}
		return contains(localPoint, bounds) ? getTooltip() : null;
	}

	private boolean contains(Panel<?> target) {
		for (UIElement child : children) {
			if (child == target || child instanceof Panel<?> panel && panel.contains(target)) {
				return true;
			}
		}
		return false;
	}

	private boolean hasTransformedAncestor() {
		for (UIElement element = this; element != null; element = element.getParent()) {
			if (element instanceof FrameworkElement<?> frameworkElement
					&& (frameworkElement.getLayoutScaleX() != 1.0
					|| frameworkElement.getLayoutScaleY() != 1.0
					|| !frameworkElement.getRenderTransform().isIdentity())) {
				return true;
			}
		}
		return false;
	}

	private static boolean containsMinecraftWidget(UIElement element) {
		if (element instanceof MinecraftWidget) {
			return true;
		}
		if (element instanceof Panel<?> panel) {
			for (UIElement child : panel.children) {
				if (containsMinecraftWidget(child)) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean isValidScale(double scale) {
		return Double.isFinite(scale)
				&& scale > 0.0
				&& scale <= Float.MAX_VALUE
				&& scale >= Float.MIN_VALUE;
	}

	private static boolean contains(FrameworkElement.LocalPoint point, Rect bounds) {
		return point.x() >= bounds.getX()
				&& point.x() <= bounds.getRight()
				&& point.y() >= bounds.getY()
				&& point.y() <= bounds.getBottom();
	}
}
