package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.resources.Identifier;

import java.util.Objects;

/**
 * Renders a player skin model and texture into a viewport. Width and height define the layout
 * viewport; the remaining rendering options correspond to Minecraft's native skin preview.
 */
public class SkinPreview extends FrameworkElement<SkinPreview> {
	private Model.Simple playerModel;
	private Identifier texture;
	private double width;
	private double height;
	private float scale;
	private float rotationX;
	private float rotationY;
	private float pivotY;

	public SkinPreview(
			Model.Simple playerModel,
			Identifier texture,
			double width,
			double height,
			float scale,
			float rotationX,
			float rotationY,
			float pivotY
	) {
		this.playerModel = Objects.requireNonNull(playerModel, "playerModel");
		this.texture = Objects.requireNonNull(texture, "texture");
		Size viewportSize = new Size(width, height);
		this.width = viewportSize.getWidth();
		this.height = viewportSize.getHeight();
		this.scale = requireFinite(scale, "scale");
		this.rotationX = requireFinite(rotationX, "rotationX");
		this.rotationY = requireFinite(rotationY, "rotationY");
		this.pivotY = requireFinite(pivotY, "pivotY");
	}

	public Model.Simple getPlayerModel() {
		return playerModel;
	}

	public SkinPreview setPlayerModel(Model.Simple playerModel) {
		this.playerModel = Objects.requireNonNull(playerModel, "playerModel");
		return this;
	}

	public Identifier getTexture() {
		return texture;
	}

	public SkinPreview setTexture(Identifier texture) {
		this.texture = Objects.requireNonNull(texture, "texture");
		return this;
	}

	public double getWidth() {
		return width;
	}

	public SkinPreview setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public SkinPreview setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	public float getScale() {
		return scale;
	}

	public SkinPreview setScale(float scale) {
		this.scale = requireFinite(scale, "scale");
		return this;
	}

	public float getRotationX() {
		return rotationX;
	}

	public SkinPreview setRotationX(float rotationX) {
		this.rotationX = requireFinite(rotationX, "rotationX");
		return this;
	}

	public float getRotationY() {
		return rotationY;
	}

	public SkinPreview setRotationY(float rotationY) {
		this.rotationY = requireFinite(rotationY, "rotationY");
		return this;
	}

	public float getPivotY() {
		return pivotY;
	}

	public SkinPreview setPivotY(float pivotY) {
		this.pivotY = requireFinite(pivotY, "pivotY");
		return this;
	}

	@Override
	protected SkinPreview self() {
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

	private static float requireFinite(float value, String name) {
		if (!Float.isFinite(value)) {
			throw new IllegalArgumentException(name + " must be finite");
		}
		return value;
	}
}
