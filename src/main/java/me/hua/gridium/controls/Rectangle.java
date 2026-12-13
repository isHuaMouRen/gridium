package me.hua.gridium.controls;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * Draws a filled rectangle. The constructor selects the fill mode; setters update its properties
 * without changing that mode.
 */
public class Rectangle extends FrameworkElement<Rectangle> {
	private double width;
	private double height;
	private @Nullable Integer color;
	private @Nullable RenderPipeline renderPipeline;
	private @Nullable TextureSetup textureSetup;
	private final Mode mode;

	public Rectangle(double width, double height, int color) {
		this(width, height, color, null, null);
	}

	public Rectangle(RenderPipeline renderPipeline, double width, double height, int color) {
		this(width, height, color, Objects.requireNonNull(renderPipeline, "renderPipeline"), null);
	}

	public Rectangle(RenderPipeline renderPipeline, TextureSetup textureSetup, double width, double height) {
		this(
				width,
				height,
				null,
				Objects.requireNonNull(renderPipeline, "renderPipeline"),
				Objects.requireNonNull(textureSetup, "textureSetup")
		);
	}

	private Rectangle(
			double width,
			double height,
			@Nullable Integer color,
			@Nullable RenderPipeline renderPipeline,
			@Nullable TextureSetup textureSetup
	) {
		Size size = new Size(width, height);
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.color = color;
		this.renderPipeline = renderPipeline;
		this.textureSetup = textureSetup;
		this.mode = textureSetup != null
				? Mode.TEXTURE
				: renderPipeline != null ? Mode.PIPELINE_COLOR : Mode.COLOR;
	}

	public double getWidth() {
		return width;
	}

	public Rectangle setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public Rectangle setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	public @Nullable Integer getColor() {
		return color;
	}

	public Rectangle setColor(int color) {
		requireMode(Mode.COLOR, Mode.PIPELINE_COLOR);
		this.color = color;
		return this;
	}

	public @Nullable RenderPipeline getRenderPipeline() {
		return renderPipeline;
	}

	public Rectangle setRenderPipeline(RenderPipeline renderPipeline) {
		requireMode(Mode.PIPELINE_COLOR, Mode.TEXTURE);
		this.renderPipeline = Objects.requireNonNull(renderPipeline, "renderPipeline");
		return this;
	}

	public @Nullable TextureSetup getTextureSetup() {
		return textureSetup;
	}

	public Rectangle setTextureSetup(TextureSetup textureSetup) {
		requireMode(Mode.TEXTURE);
		this.textureSetup = Objects.requireNonNull(textureSetup, "textureSetup");
		return this;
	}

	@Override
	protected Rectangle self() {
		return this;
	}

	@Override
	protected Size measureContent(Size availableSize) {
		return new Size(width, height);
	}

	@Override
	protected void renderOverride(GridRenderer renderer) {
		renderer.render(this);
	}

	private void requireMode(Mode... supportedModes) {
		for (Mode supportedMode : supportedModes) {
			if (mode == supportedMode) {
				return;
			}
		}
		throw new IllegalStateException("This property is not available for the rectangle's rendering mode");
	}

	private enum Mode {
		COLOR,
		PIPELINE_COLOR,
		TEXTURE
	}
}
