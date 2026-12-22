package ua.ukrpolice;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CarEntity extends Entity {
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> PLATE = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> SIREN = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BOOLEAN);

    private float speed;
    private int lerpSteps;
    private double lx, ly, lz, lyaw;

    public CarEntity(EntityType<? extends CarEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
        setMaxUpStep(1.0F);
    }

    public void setup(CarType type) {
        entityData.set(TYPE, type.ordinal());
        entityData.set(PLATE, randomPlate(type.police));
    }

    private String randomPlate(boolean police) {
        String digits = String.format("%04d", random.nextInt(10000));
        if (police) return digits;
        String[] regions = {"АА", "ВО", "ВС", "АЕ", "АХ", "ВН", "АС", "АІ"};
        String letters = "АВСЕНІКМОРТХ";
        return regions[random.nextInt(regions.length)] + " " + digits + " "
                + letters.charAt(random.nextInt(letters.length()))
                + letters.charAt(random.nextInt(letters.length()));
    }

    public CarType carType() { return CarType.byIndex(entityData.get(TYPE)); }
    public String plate() { return entityData.get(PLATE); }
    public boolean siren() { return entityData.get(SIREN); }

    @Override
    protected void defineSynchedData() {
        entityData.define(TYPE, 0);
        entityData.define(PLATE, "");
        entityData.define(SIREN, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(TYPE, tag.getInt("CarType"));
        entityData.set(PLATE, tag.getString("Plate"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("CarType", entityData.get(TYPE));
        tag.putString("Plate", plate());
    }

    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean canBeCollidedWith() { return true; }
    @Override protected boolean canAddPassenger(Entity e) { return getPassengers().size() < 2; }
    @Override public double getPassengersRidingOffset() { return 0.3; }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity e ? e : null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        if (!hasPassenger(passenger)) return;
        double side = getPassengers().indexOf(passenger) == 0 ? 0.4 : -0.4; // кермо зліва
        Vec3 off = new Vec3(side, 0, 0).yRot((float) Math.toRadians(-getYRot()));
        move.accept(passenger, getX() + off.x,
                getY() + getPassengersRidingOffset() + passenger.getMyRidingOffset(), getZ() + off.z);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            // Shift + ПКМ: увімкнути або вимкнути сирену
            if (!carType().police) return InteractionResult.PASS;
            if (!level().isClientSide) entityData.set(SIREN, !siren());
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Удар гравця забирає порожнє авто
        if (!(source.getEntity() instanceof Player p) || isVehicle() || isRemoved()) return false;
        if (!level().isClientSide) {
            if (!p.getAbilities().instabuild) spawnAtLocation(UkrPolice.CARS.get(carType()).get());
            discard();
        }
        return true;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        lx = x; ly = y; lz = z; lyaw = yRot;
        lerpSteps = 10;
    }

    @Override
    public void tick() {
        super.tick();
        if (isControlledByLocalInstance()) {
            lerpSteps = 0;
            drive();
        } else {
            setDeltaMovement(Vec3.ZERO);
            if (lerpSteps > 0) {
                double x = getX() + (lx - getX()) / lerpSteps;
                double y = getY() + (ly - getY()) / lerpSteps;
                double z = getZ() + (lz - getZ()) / lerpSteps;
                setYRot(getYRot() + (float) net.minecraft.util.Mth.wrapDegrees(lyaw - getYRot()) / lerpSteps);
                lerpSteps--;
                setPos(x, y, z);
            }
        }
        if (!level().isClientSide && siren() && tickCount % 10 == 0) {
            float pitch = tickCount % 20 == 0 ? 1.4F : 1.0F;
            level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.NEUTRAL, 2.0F, pitch);
        }
    }

    private void drive() {
        float gas = 0, turn = 0;
        if (getControllingPassenger() instanceof Player p) {
            gas = p.zza;
            turn = p.xxa;
        }
        if (gas > 0) speed = Math.min(speed + 0.025F, 0.8F);
        else if (gas < 0) speed = Math.max(speed - 0.04F, -0.25F);
        else speed *= 0.93F;

        if (Math.abs(speed) > 0.01F) {
            setYRot(getYRot() - Math.signum(turn) * 4.0F * Math.signum(speed));
        }
        Vec3 dir = Vec3.directionFromRotation(0, getYRot());
        double vy = onGround() ? -0.08 : getDeltaMovement().y - 0.08;
        setDeltaMovement(dir.x * speed, vy, dir.z * speed);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) speed *= 0.5F;
    }
}
