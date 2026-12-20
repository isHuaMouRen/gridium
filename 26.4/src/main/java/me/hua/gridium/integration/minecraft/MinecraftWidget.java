package me.hua.gridium.integration.minecraft;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Rect;
import me.hua.gridium.core.RenderTransform;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import me.hua.gridium.rendering.PixelBounds;
import net.minecraft.client.gui.components.AbstractWidget;

import java.util.Objects;

/**
 * Adapts a native Minecraft widget to Grid layout. Register the wrapped widget with its Screen
 * using {@code addWidget}, not {@code addRenderableWidget}; this element extracts its render state.
 *
 * <p>The registration roles are deliberately separate:
 * <ul>
 *   <li>{@code Screen.addWidget(...)} registers the widget with Minecraft's input system.</li>
 *   <li>{@link MinecraftWidget} applies Gridium layout bounds to the native widget.</li>
 *   <li>{@code Grid.draw(...)} extracts and renders the widget through
 *       {@code MinecraftGridRenderer}.</li>
 *   <li>{@code Screen.removeWidget(...)} unregisters a widget removed from the Screen; use
 *       {@code Screen.clearWidgets()} when rebuilding all Screen widgets.</li>
 * </ul>
 * Do not call both {@code addWidget(...)} and {@code addRenderableWidget(...)} for the same widget,
 * because that would register rendering twice and leave Gridium without control of the widget's
 * layout position. Removing or clearing a {@link me.hua.gridium.layout.Panel} does not unregister
 * the widget from the {@code Screen}. Screen lifecycle code must pair {@code addWidget(...)} with
 * {@code removeWidget(...)} when dynamically unregistering an individual widget.</p>
 *
 * <p>Layout scaling and visual render transforms are not supported on this element or its owning
 * panels because they would separate the rendered widget from its native hitbox. The native
 * widget's hitbox follows the independently rounded edges of the arranged {@link Rect}, and may
 * extend beyond a panel or the screen viewport; Gridium does not clip widget drawing or input. Use
 * a native widget only inside an area you intend to expose for input. Hiding the element also
 * disables native input, while preserving the native widget's focus; showing it again makes it
 * interactive with that focus state intact.</p>
 */
public class MinecraftWidget extends FrameworkElement<MinecraftWidget> {
	private final AbstractWidget widget;

	public MinecraftWidget(AbstractWidget widget) {
		this.widget = Objects.requireNonNull(widget, "widget");
		super.setVisible(widget.isVisible());
	}

	public AbstractWidget getWidget() {
		return widget;
	}

	@Override
	public MinecraftWidget setLayoutScale(double scaleX, double scaleY) {
		if (scaleX != 1.0 || scaleY != 1.0) {
			throw new IllegalStateException(
					"MinecraftWidget does not support layout scaling; native input uses the widget bounds"
			);
		}
		return super.setLayoutScale(scaleX, scaleY);
	}

	@Override
	public MinecraftWidget setRenderTransform(RenderTransform renderTransform) {
		Objects.requireNonNull(renderTransform, "renderTransform");
		if (!renderTransform.isIdentity()) {
			throw new IllegalStateException(
					"MinecraftWidget does not support render transforms; native input uses the widget bounds"
			);
		}
		return super.setRenderTransform(renderTransform);
	}

	@Override
	public boolean isVisible() {
		return super.isVisible() && widget.isVisible();
	}

	@Override
	public MinecraftWidget setVisible(boolean visible) {
		super.setVisible(visible);
		widget.setVisible(visible);
		return this;
	}

	@Override
	protected MinecraftWidget self() {
		return this;
	}

	@Override
	protected Size measureContent(Size availableSize) {
		return new Size(widget.getWidth(), widget.getHeight());
	}

	@Override
	protected void arrangeContent(Rect finalRect) {
		PixelBounds bounds = PixelBounds.from(finalRect);
		widget.setPosition(
				bounds.left(),
				bounds.top()
		);
		widget.setSize(
				bounds.width(),
				bounds.height()
		);
	}

	@Override
	protected void renderOverride(GridRenderer renderer) {
		renderer.render(this);
	}
}
