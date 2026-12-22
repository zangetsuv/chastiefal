package dev.chastiefol.item;

import dev.chastiefol.client.ChastiefolGeoModel;
import dev.chastiefol.client.ChastiefolItemRenderer;
import dev.chastiefol.content.ChastiefolForms;
import dev.chastiefol.entity.SpiritBladeEntity;
import dev.chastiefol.content.ModContent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public class ChastiefolItem extends Item implements GeoItem {
    private static final String FORM_TAG = "ChastiefolForm";
    private static final RawAnimation TRANSFORM = RawAnimation.begin().thenPlay("animation.chastiefol.transform");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.chastiefol.attack");
    private static final List<RawAnimation> FORM_ANIMATIONS = List.of(
            RawAnimation.begin().thenLoop("animation.chastiefol.spear"),
            RawAnimation.begin().thenLoop("animation.chastiefol.guardian"),
            RawAnimation.begin().thenLoop("animation.chastiefol.fossilization"),
            RawAnimation.begin().thenLoop("animation.chastiefol.sunflower"),
            RawAnimation.begin().thenLoop("animation.chastiefol.increase"),
            RawAnimation.begin().thenLoop("animation.chastiefol.cloth"),
            RawAnimation.begin().thenLoop("animation.chastiefol.luminosity"),
            RawAnimation.begin().thenLoop("animation.chastiefol.pollen_garden")
    );

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ChastiefolItem(Properties properties) {
        super(properties);
        GeoItem.registerSyncedAnimatable(this);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ChastiefolItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ChastiefolItemRenderer();
                return renderer;
            }
        });
    }

    public static int getFormIndex(ItemStack stack) {
        return Math.floorMod(stack.getOrCreateTag().getInt(FORM_TAG), ChastiefolForms.ALL.size());
    }

    public static void setForm(ItemStack stack, int formIndex) {
        if (formIndex < 0 || formIndex >= ChastiefolForms.ALL.size()) return;
        stack.getOrCreateTag().putInt(FORM_TAG, formIndex);
        stack.getOrCreateTag().putBoolean("ChastiefolTransforming", true);
        stack.getOrCreateTag().putLong("ChastiefolTransformUntil", 0L);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, state -> {
            ItemStack stack = state.getData(software.bernie.geckolib.constant.DataTickets.ITEMSTACK);
            if (stack == null) return PlayState.STOP;
            if (stack.getOrCreateTag().getBoolean("ChastiefolTransforming")) {
                stack.getTag().remove("ChastiefolTransforming");
                return state.setAndContinue(TRANSFORM);
            }
            return state.setAndContinue(FORM_ANIMATIONS.get(getFormIndex(stack)));
        }).triggerableAnim("attack", ATTACK).triggerableAnim("transform", TRANSFORM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);

        int form = getFormIndex(stack);
        activate(level, player, stack, form);
        if (level instanceof ServerLevel serverLevel) {
            GeoItem.getOrAssignId(stack, serverLevel);
            triggerAnim(player, GeoItem.getId(stack), "main", "attack");
        }
        player.getCooldowns().addCooldown(this, form == 7 ? 48 : form == 4 ? 28 : 18);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.25f + level.random.nextFloat() * 0.3f);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private boolean activate(Level level, Player player, ItemStack stack, int form) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition();
        AABB reach = player.getBoundingBox().expandTowards(look.scale(5.0)).inflate(1.15, 0.9, 1.15);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, reach,
                target -> target.isAlive() && target != player && target.isPickable() && player.hasLineOfSight(target));
        targets.sort((left, right) -> Double.compare(player.distanceToSqr(left), player.distanceToSqr(right)));

        switch (form) {
            case 0 -> {
                // A piercing lunge echoes King's spear technique; holding jump grants a short, directed flight burst.
                LivingEntity target = firstTarget(targets);
                if (target != null) {
                    target.hurt(player.damageSources().playerAttack(player), 14.0f);
                    target.knockback(1.25, -look.x, -look.z);
                }
                player.setDeltaMovement(player.getDeltaMovement().add(look.scale(0.72)).add(0, 0.14, 0));
                player.hurtMarked = true;
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 34, 0, false, false));
                particles(level, ParticleTypes.CRIT, player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.45, 0.35, 0.45, 0.1);
                return true;
            }
            case 1 -> {
                // Guardian stance: a short-lived protective aura followed by a close-range knockback pulse.
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1, false, true));
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(3.2), e -> e != player && e.isAlive() && !e.isAlliedTo(player))) {
                    target.hurt(player.damageSources().playerAttack(player), 5.0f);
                    target.knockback(1.4, player.getX() - target.getX(), player.getZ() - target.getZ());
                }
                particles(level, ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.1, player.getZ(), 24, 1.1, 0.7, 1.1, 0.035);
                return true;
            }
            case 2 -> {
                LivingEntity target = firstTarget(targets);
                if (target == null) {
                    player.displayClientMessage(Component.translatable("message.chastiefol.need_target"), true);
                    return false;
                }
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 5, false, true));
                target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 2, false, true));
                target.hurt(player.damageSources().playerAttack(player), 7.0f);
                particles(level, ParticleTypes.CRIT, target.getX(), target.getY() + 0.6, target.getZ(), 18, 0.4, 0.5, 0.4, 0.12);
                return true;
            }
            case 3 -> {
                // Sunflower releases a focused magical blast at the first solid point along the gaze.
                Vec3 point = origin.add(look.scale(12));
                var hit = level.clip(new net.minecraft.world.level.ClipContext(origin, point,
                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
                point = hit.getLocation();
                AABB blast = new AABB(point, point).inflate(3.0);
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, blast, e -> e != player && e.isAlive() && player.hasLineOfSight(e))) {
                    target.hurt(player.damageSources().indirectMagic(player, player), 10.0f);
                    target.setSecondsOnFire(2);
                    target.knockback(0.8, target.getX() - point.x, target.getZ() - point.z);
                }
                particles(level, ParticleTypes.FLAME, point.x, point.y, point.z, 32, 1.2, 0.7, 1.2, 0.025);
                particles(level, ParticleTypes.END_ROD, point.x, point.y, point.z, 22, 0.8, 0.8, 0.8, 0.035);
                return true;
            }
            case 4 -> {
                // Increase sends visible spirit blades to several nearby targets; each blade homes server-side.
                List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(18.0), entity -> entity != player && entity.isAlive()
                                && entity.isPickable() && !entity.isAlliedTo(player));
                nearby.sort((left, right) -> Double.compare(player.distanceToSqr(left), player.distanceToSqr(right)));
                int bladeCount = 0;
                int targetCount = 0;
                for (LivingEntity target : nearby) {
                    if (!player.hasLineOfSight(target) || targetCount >= 4) continue;
                    int bladesForTarget = targetCount == 0 ? 4 : 2;
                    for (int blade = 0; blade < bladesForTarget && bladeCount < 10; blade++) {
                        SpiritBladeEntity spiritBlade = new SpiritBladeEntity(level, player, target, 5.0f);
                        double spread = (blade - (bladesForTarget - 1) * 0.5) * 0.32;
                        spiritBlade.setPos(spiritBlade.getX() - look.z * spread, spiritBlade.getY() + spread * 0.55,
                                spiritBlade.getZ() + look.x * spread);
                        level.addFreshEntity(spiritBlade);
                        bladeCount++;
                    }
                    targetCount++;
                }
                if (bladeCount == 0) {
                    LivingEntity target = firstTarget(targets);
                    if (target != null && !target.isAlliedTo(player)) {
                        for (int blade = 0; blade < 4; blade++) {
                            SpiritBladeEntity spiritBlade = new SpiritBladeEntity(level, player, target, 5.0f);
                            level.addFreshEntity(spiritBlade);
                            bladeCount++;
                        }
                    }
                }
                particles(level, ParticleTypes.CRIT, origin.x, origin.y, origin.z, 18, 0.45, 0.35, 0.45, 0.12);
                return true;
            }
            case 5 -> {
                // Yggdra Cloth becomes a layered personal ward and briefly shelters nearby allies.
                for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5), e -> e.isAlive() && (e == player || e.isAlliedTo(player)))) {
                    ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1, false, true));
                    ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 0, false, true));
                }
                particles(level, ParticleTypes.COMPOSTER, player.getX(), player.getY() + 1.0, player.getZ(), 48, 1.3, 1.1, 1.3, 0.02);
                return true;
            }
            case 6 -> {
                // Luminosity is a narrow, bright lance that travels through a short line of sight.
                int hits = 0;
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(look.scale(16)).inflate(1.0), e -> e != player && e.isAlive() && player.hasLineOfSight(e))) {
                    Vec3 toTarget = target.getBoundingBox().getCenter().subtract(origin);
                    double along = toTarget.dot(look);
                    if (along < 0 || along > 16 || toTarget.subtract(look.scale(along)).lengthSqr() > 2.5) continue;
                    target.hurt(player.damageSources().indirectMagic(player, player), 12.0f);
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, false, true));
                    particles(level, ParticleTypes.END_ROD, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 18, 0.4, 0.7, 0.4, 0.04);
                    if (++hits >= 4) break;
                }
                for (int step = 1; step <= 12; step++) {
                    Vec3 beamPoint = origin.add(look.scale(step));
                    particles(level, ParticleTypes.END_ROD, beamPoint.x, beamPoint.y, beamPoint.z, 2, 0.08, 0.08, 0.08, 0.005);
                }
                return true;
            }
            case 7 -> {
                // Pollen Garden blooms around the wielder, healing and guarding the nearby party.
                AABB garden = player.getBoundingBox().inflate(7.0, 3.5, 7.0);
                for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, garden, e -> e.isAlive() && (e == player || e.isAlliedTo(player)))) {
                    ally.heal(7.0f);
                    ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 140, 1, false, true));
                    ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, false, true));
                }
                particles(level, ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 60, 3.2, 1.5, 3.2, 0.05);
                particles(level, ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 32, 2.8, 1.0, 2.8, 0.025);
                return true;
            }
            default -> { return false; }
        }
    }

    private static LivingEntity firstTarget(List<LivingEntity> targets) {
        return targets.isEmpty() ? null : targets.get(0);
    }

    private static void particles(Level level, net.minecraft.core.particles.ParticleOptions particle,
                                  double x, double y, double z, int count, double spreadX, double spreadY, double spreadZ, double speed) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(particle, x, y, z, count, spreadX, spreadY, spreadZ, speed);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        ChastiefolForms.Form form = ChastiefolForms.get(getFormIndex(stack));
        tooltip.add(Component.translatable("tooltip.chastiefol.form", form.number(), Component.translatable("form.chastiefol." + form.id())).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.chastiefol.power", Component.translatable("power.chastiefol." + form.id())).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.chastiefol.controls").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
