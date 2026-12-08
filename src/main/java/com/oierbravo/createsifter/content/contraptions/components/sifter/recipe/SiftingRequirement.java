package com.oierbravo.createsifter.content.contraptions.components.sifter.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;

public record SiftingRequirement(Identifier type, Either<Float, Identifier> value) {
    private static final Codec<SiftingRequirement> RAW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("type").forGetter(SiftingRequirement::type),
            Codec.either(Codec.FLOAT, Identifier.CODEC).fieldOf("value").forGetter(SiftingRequirement::value)
    ).apply(instance, SiftingRequirement::new));

    public static final Codec<SiftingRequirement> CODEC = RAW_CODEC.validate(requirement -> {
        boolean valid = switch (requirement.type.getPath()) {
            case "biome", "biome_tag" -> requirement.value.right().isPresent();
            case "min_speed", "max_speed", "min_y", "max_y", "min_temperature", "max_temperature",
                    "min_downfall", "max_downfall" -> requirement.value.left().isPresent();
            default -> false;
        };
        return valid && requirement.type.getNamespace().equals("mechanicals")
                ? DataResult.success(requirement)
                : DataResult.error(() -> "Invalid sifting requirement: " + requirement.type);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, SiftingRequirement> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public Component description() {
        return Component.translatable("createsifter.recipe.requirement." + type.getPath(),
                value.map(String::valueOf, Identifier::toString));
    }

    public boolean isSpeedRequirement() {
        return type.getPath().equals("min_speed") || type.getPath().equals("max_speed");
    }

    public boolean test(Level level, BlockPos pos, float speed) {
        var biome = level.getBiome(pos);
        float number = value.left().orElse(0f);
        return switch (type.getPath()) {
            case "min_speed" -> speed >= number;
            case "max_speed" -> speed <= number;
            case "min_y" -> pos.getY() + 0.5 >= number;
            case "max_y" -> pos.getY() + 0.5 <= number;
            case "biome" -> biome.is(ResourceKey.create(Registries.BIOME, value.right().orElseThrow()));
            case "biome_tag" -> biome.is(TagKey.create(Registries.BIOME, value.right().orElseThrow()));
            case "min_temperature" -> biome.value().getBaseTemperature() >= number;
            case "max_temperature" -> biome.value().getBaseTemperature() <= number;
            case "min_downfall" -> biome.value().getModifiedClimateSettings().downfall() >= number;
            case "max_downfall" -> biome.value().getModifiedClimateSettings().downfall() <= number;
            default -> false;
        };
    }
}
