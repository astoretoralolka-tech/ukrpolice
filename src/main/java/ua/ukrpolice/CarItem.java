package ua.ukrpolice;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** Предмет, яким ставлять авто на блок. */
public class CarItem extends Item {
    private final CarType type;

    public CarItem(CarType type, Properties props) {
        super(props);
        this.type = type;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        if (!level.isClientSide) {
            Vec3 pos = Vec3.atBottomCenterOf(ctx.getClickedPos().relative(ctx.getClickedFace()));
            CarEntity car = new CarEntity(UkrPolice.CAR.get(), level);
            car.moveTo(pos.x, pos.y, pos.z, ctx.getRotation(), 0);
            if (!level.noCollision(car)) return InteractionResult.FAIL;
            car.setup(type);
            level.addFreshEntity(car);
            if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) {
                ctx.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
