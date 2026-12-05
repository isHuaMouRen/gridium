package me.hua.gridium.rendering;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MinecraftGraphicsSignatureTest {
	@Test
	void targetMinecraftSupportsGridiumTextAndFillOverloads() throws NoSuchMethodException {
		assertMethod(
				"text",
				Font.class,
				String.class,
				int.class,
				int.class,
				int.class,
				boolean.class
		);
		assertMethod(
				"text",
				Font.class,
				FormattedCharSequence.class,
				int.class,
				int.class,
				int.class,
				boolean.class
		);
		assertMethod(
				"text",
				Font.class,
				Component.class,
				int.class,
				int.class,
				int.class,
				boolean.class
		);
		assertMethod(
				"textWithWordWrap",
				Font.class,
				FormattedText.class,
				int.class,
				int.class,
				int.class,
				int.class,
				boolean.class
		);
		assertMethod(
				"fill",
				RenderPipeline.class,
				TextureSetup.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"fillGradient",
				int.class,
				int.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
	}

	@Test
	void targetMinecraftSupportsGridiumTextureOverloads() throws NoSuchMethodException {
		assertMethod(
				"blit",
				Identifier.class,
				int.class,
				int.class,
				int.class,
				int.class,
				float.class,
				float.class,
				float.class,
				float.class
		);
		assertMethod(
				"blit",
				GpuTextureView.class,
				GpuSampler.class,
				int.class,
				int.class,
				int.class,
				int.class,
				float.class,
				float.class,
				float.class,
				float.class
		);
		assertMethod(
				"blit",
				RenderPipeline.class,
				Identifier.class,
				int.class,
				int.class,
				float.class,
				float.class,
				int.class,
				int.class,
				int.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"blitSprite",
				RenderPipeline.class,
				Identifier.class,
				int.class,
				int.class,
				int.class,
				int.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
	}

	@Test
	void targetMinecraftSupportsGridiumItemEntityAndProfileOverloads() throws NoSuchMethodException {
		assertMethod(
				"horizontalLine",
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"verticalLine",
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"outline",
				int.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"textWithBackdrop",
				Font.class,
				Component.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"itemDecorations",
				Font.class,
				net.minecraft.world.item.ItemStack.class,
				int.class,
				int.class,
				String.class
		);
		assertMethod(
				"fakeItem",
				net.minecraft.world.item.ItemStack.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"map",
				net.minecraft.client.renderer.state.MapRenderState.class
		);
		assertMethod(
				"entity",
				net.minecraft.client.renderer.entity.state.EntityRenderState.class,
				float.class,
				org.joml.Vector3fc.class,
				org.joml.Quaternionfc.class,
				org.joml.Quaternionfc.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"skin",
				net.minecraft.client.model.Model.Simple.class,
				Identifier.class,
				float.class,
				float.class,
				float.class,
				float.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"book",
				net.minecraft.client.model.object.book.BookModel.class,
				Identifier.class,
				float.class,
				float.class,
				float.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"bannerPattern",
				net.minecraft.client.model.object.banner.BannerFlagModel.class,
				net.minecraft.world.item.DyeColor.class,
				net.minecraft.world.level.block.entity.BannerPatternLayers.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
		assertMethod(
				"profilerChart",
				java.util.List.class,
				int.class,
				int.class,
				int.class,
				int.class
		);
	}

	private static void assertMethod(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
		Method method = GuiGraphicsExtractor.class.getDeclaredMethod(name, parameterTypes);
		assertNotNull(method, "Missing Minecraft 26.3 GuiGraphicsExtractor method: " + name);
	}
}
