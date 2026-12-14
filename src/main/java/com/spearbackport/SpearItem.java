package com.spearbackport;

import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.item.consume.UseAction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class SpearItem extends Item {
    private static final Identifier REACH_ID = Identifier.of("spear_backport", "spear_reach");
    private final float damage;

    public SpearItem(ToolMaterial material, Settings settings) {
        super(build(material, settings));
        this.damage = 1.0f + material.attackDamageBonus();
    }

    private static Settings build(ToolMaterial material, Settings settings) {
        float dmg = 1.0f + material.attackDamageBonus();
        // إعدادات السيف (متانة، إصلاح، خصم متانة بالضرب) ثم نستبدل الصفات
        Settings s = material.applySwordSettings(settings, 1.0f, -2.4f);
        return s.attributeModifiers(AttributeModifiersComponent.builder()
                .add(EntityAttributes.ATTACK_DAMAGE,
                        new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, dmg, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.ATTACK_SPEED,
                        new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID, -2.4, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                // مدى أطول للطعن (+1 بلوك)
                .add(EntityAttributes.ENTITY_INTERACTION_RANGE,
                        new EntityAttributeModifier(REACH_ID, 1.0, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                .build());
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.SPEAR;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user.getItemCooldownManager().isCoolingDown(user.getStackInHand(hand))) {
            return ActionResult.FAIL;
        }
        user.setCurrentHand(hand);
        return ActionResult.CONSUME;
    }

    // شحن: امسك كليك يمين ثم اترك = اندفاع للأمام يضرب اللي قدامك
    @Override
    public boolean onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        int used = getMaxUseTime(stack, user) - remainingUseTicks;
        if (used < 10 || !(user instanceof PlayerEntity player)) {
            return false;
        }
        Vec3d look = user.getRotationVector();
        float power = Math.min(used, 30) / 30.0f;
        user.addVelocity(look.multiply(1.4 * power));
        user.velocityModified = true;

        if (world instanceof ServerWorld serverWorld) {
            var box = user.getBoundingBox().stretch(look.multiply(4.0)).expand(1.0);
            List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, box, e -> e != user && e.isAlive());
            for (LivingEntity target : targets) {
                target.damage(serverWorld, user.getDamageSources().playerAttack(player), damage * (1.0f + power));
                target.takeKnockback(0.8 * power, -look.x, -look.z);
            }
            stack.damage(1, user, EquipmentSlot.MAINHAND);
        }
        player.getItemCooldownManager().set(stack, 40);
        return true;
    }
}
