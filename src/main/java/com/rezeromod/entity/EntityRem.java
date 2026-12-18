package com.rezeromod.entity;

import com.rezeromod.ReZeroMod;
import com.rezeromod.ai.EntityAISubtleFollow;
import com.rezeromod.client.ClientEvents;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class EntityRem extends EntityCreature {

    private static final DataParameter<Integer> PAT_TIMER = EntityDataManager.createKey(EntityRem.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> KISS_TIMER = EntityDataManager.createKey(EntityRem.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> INTIMATE_TIMER = EntityDataManager.createKey(EntityRem.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> SHY_TIMER = EntityDataManager.createKey(EntityRem.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> SHY_SIDE = EntityDataManager.createKey(EntityRem.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> ONI_MODE = EntityDataManager.createKey(EntityRem.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> AFFECTION = EntityDataManager.createKey(EntityRem.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> LAST_ACTION = EntityDataManager.createKey(EntityRem.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> SLEEPING = EntityDataManager.createKey(EntityRem.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> GUARDING = EntityDataManager.createKey(EntityRem.class, DataSerializers.BOOLEAN);

    public static final int ACTION_NONE = 0;
    public static final int ACTION_PAT = 1;
    public static final int ACTION_KISS = 2;
    public static final int ACTION_INTIMATE = 3;
    public static final int INTIMATE_MAX = 90;

    public float patWeight, prevPatWeight;
    public float kissWeight, prevKissWeight;
    public float intimateWeight, prevIntimateWeight;
    public float blushLevel, prevBlushLevel;
    public float shyWeight, prevShyWeight;
    public float oniWeight, prevOniWeight;
    public float sleepWeight, prevSleepWeight;

    private UUID ownerUUID;
    private int oniCooldown = 0;
    private int recentActionTimer = 0;
    private double sleepX, sleepY, sleepZ;
    private float sleepYaw;

    public final LinkedList<String[]> chatMemory = new LinkedList<String[]>();

    private static final String[] PAT_LINES_LOW = {
        "§b[Рем]§f Ой... Пожалуйста, не делайте этого так внезапно...",
        "§b[Рем]§f Рем всего лишь горничная, но... спасибо вам.",
        "§b[Рем]§f У вас очень тёплая рука... *тихо вздыхает*"
    };

    private static final String[] PAT_LINES_HIGH = {
        "§b[Рем]§f Мм... Когда вы гладите Рем по голове, на душе так спокойно.",
        "§b[Рем]§f Если это вы, можете гладить Рем сколько угодно раз!",
        "§b[Рем]§f Н-не смотрите на меня так пристально, пока гладите... Рем смущается!"
    };

    private static final String[] KISS_LINES = {
        "§b[Рем]§f М-мм?! П-прямо в губы... У Рем сейчас сердце выпрыгнет...",
        "§b[Рем]§f Э-это нечестно, так внезапно... Но Рем совсем не против...",
        "§b[Рем]§f *сильно краснеет и отводит взгляд* Вы... правда так сильно любите Рем?"
    };

    private static final String[] INTIMATE_LINES = {
        "§b[Рем]§f А-ах... П-пожалуйста, помягче... Рем вся ваша...",
        "§b[Рем]§f Мм... Не останавливайтесь... Рем так хорошо рядом с вами...",
        "§b[Рем]§f *тяжело дышит и жмурится* Вы сводите Рем с ума..."
    };

    private static final String[] ONI_LINES = {
        "§b[Рем]§c Не смейте приближаться к нему!",
        "§b[Рем]§c Рем не позволит причинить вам вред!",
        "§b[Рем]§c Встаньте за спину Рем. Я разберусь с этим."
    };

    public EntityRem(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.8F);
        this.setCustomNameTag("Рем");
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(PAT_TIMER, 0);
        this.dataManager.register(KISS_TIMER, 0);
        this.dataManager.register(INTIMATE_TIMER, 0);
        this.dataManager.register(SHY_TIMER, 0);
        this.dataManager.register(SHY_SIDE, 1);
        this.dataManager.register(ONI_MODE, false);
        this.dataManager.register(AFFECTION, 20);
        this.dataManager.register(LAST_ACTION, ACTION_NONE);
        this.dataManager.register(SLEEPING, false);
        this.dataManager.register(GUARDING, false);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.30D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(24.0D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.0D);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIAttackMelee(this, 1.25D, true));
        this.tasks.addTask(2, new EntityAISubtleFollow(this));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.55D, 0.02F));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F, 0.035F));
        this.tasks.addTask(7, new EntityAILookIdle(this));

        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAIDefendOwner(this));
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Nullable
    public EntityPlayer getOwnerPlayer() {
        if (this.ownerUUID == null) return null;
        return this.world.getPlayerEntityByUUID(this.ownerUUID);
    }

    public void setOwnerPlayer(EntityPlayer player) {
        this.ownerUUID = player.getUniqueID();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!this.world.isRemote) {
            if (this.ownerUUID == null && this.ticksExisted % 20 == 0) {
                EntityPlayer nearest = this.world.getClosestPlayerToEntity(this, 16.0D);
                if (nearest != null) {
                    this.ownerUUID = nearest.getUniqueID();
                }
            }

            int pat = this.getPatTimer();
            if (pat > 0) this.setPatTimer(pat - 1);

            int kiss = this.getKissTimer();
            if (kiss > 0) this.setKissTimer(kiss - 1);

            int intimate = this.getIntimateTimer();
            if (intimate > 0) {
                EntityPlayer owner = this.getOwnerPlayer();
                if (owner != null) {
                    this.setPosition(owner.posX, owner.posY, owner.posZ);
                    this.motionX = 0.0D;
                    this.motionZ = 0.0D;
                }

                if (this.ticksExisted % 12 == 0) {
                    float pitch = 1.25F + this.rand.nextFloat() * 0.25F;
                    this.playSound(SoundEvents.ENTITY_SLIME_SQUISH, 0.45F, pitch);
                }

                if (intimate < INTIMATE_MAX) {
                    this.setIntimateTimer(intimate + 1);
                } else if (owner != null && owner.isSneaking()) {
                    this.setIntimateTimer(0);
                    this.setShyTimer(150);
                    this.setShySide(this.rand.nextBoolean() ? 1 : -1);
                    this.playSound(SoundEvents.ENTITY_PLAYER_SPLASH, 0.35F, 1.4F);
                    this.world.setEntityState(this, (byte) 11);
                }
            }

            if (this.isSleepingInBed()) {
                this.getNavigator().clearPath();
                this.setPosition(this.sleepX, this.sleepY, this.sleepZ);
                this.rotationYaw = this.sleepYaw;
                this.renderYawOffset = this.sleepYaw;
                this.rotationYawHead = this.sleepYaw;
                this.motionX = 0.0D;
                this.motionY = 0.0D;
                this.motionZ = 0.0D;
            } else if (this.isGuardingBed()) {
                this.getNavigator().clearPath();
                EntityPlayer owner = this.getOwnerPlayer();
                if (owner != null) {
                    this.faceEntity(owner, 30.0F, 30.0F);
                }
            }

            int shy = this.getShyTimer();
            if (shy > 0) this.setShyTimer(shy - 1);

            if (this.recentActionTimer > 0) {
                this.recentActionTimer--;
                if (this.recentActionTimer == 0) {
                    this.setLastAction(ACTION_NONE);
                }
            }

            if (pat > 0 || kiss > 0 || intimate > 0) {
                this.getNavigator().clearPath();
                EntityPlayer owner = this.getOwnerPlayer();
                if (owner != null && this.getDistanceSq(owner) < 16.0D && intimate == 0) {
                    this.faceEntity(owner, 30.0F, 30.0F);
                }
            }

            EntityLivingBase target = this.getAttackTarget();
            if (target != null && target.isEntityAlive()) {
                if (!this.isOniMode()) {
                    this.setOniMode(true);
                    this.world.setEntityState(this, (byte) 9);
                    EntityPlayer owner = this.getOwnerPlayer();
                    if (owner != null) {
                        owner.sendMessage(new TextComponentString(ONI_LINES[this.rand.nextInt(ONI_LINES.length)]));
                    }
                }
                this.oniCooldown = 100;
            } else if (this.oniCooldown > 0) {
                this.oniCooldown--;
                if (this.oniCooldown == 0) {
                    this.setOniMode(false);
                }
            }

            if (this.ticksExisted % 80 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(1.0F);
            }
        } else {
            this.prevPatWeight = this.patWeight;
            this.prevKissWeight = this.kissWeight;
            this.prevIntimateWeight = this.intimateWeight;
            this.prevBlushLevel = this.blushLevel;
            this.prevShyWeight = this.shyWeight;
            this.prevOniWeight = this.oniWeight;
            this.prevSleepWeight = this.sleepWeight;

            float targetPat = (this.getPatTimer() > 0) ? 1.0F : 0.0F;
            this.patWeight += (targetPat - this.patWeight) * 0.18F;

            float targetKiss = (this.getKissTimer() > 0) ? 1.0F : 0.0F;
            this.kissWeight += (targetKiss - this.kissWeight) * 0.16F;

            float targetIntimate = (this.getIntimateTimer() > 0) ? 1.0F : 0.0F;
            this.intimateWeight += (targetIntimate - this.intimateWeight) * 0.16F;

            float targetSleep = this.isSleepingInBed() ? 1.0F : 0.0F;
            this.sleepWeight += (targetSleep - this.sleepWeight) * 0.14F;

            boolean isIntense = this.getKissTimer() > 0
                || this.getIntimateTimer() > 0
                || ((this.getLastAction() == ACTION_KISS || this.getLastAction() == ACTION_INTIMATE) && this.getShyTimer() > 0);
            boolean shouldBlush = this.getPatTimer() > 0
                || this.getKissTimer() > 0
                || this.getIntimateTimer() > 0
                || this.getShyTimer() > 0
                || this.isSleepingInBed();
            float targetBlush = !shouldBlush ? 0.0F : (isIntense ? 1.0F : 0.68F);
            float blushSpeed = shouldBlush ? 0.14F : 0.025F;
            this.blushLevel += (targetBlush - this.blushLevel) * blushSpeed;

            float targetShy = (this.getShyTimer() > 0
                && this.getPatTimer() <= 0
                && this.getKissTimer() <= 0
                && this.getIntimateTimer() <= 0) ? 1.0F : 0.0F;
            this.shyWeight += (targetShy - this.shyWeight) * 0.12F;

            float targetOni = this.isOniMode() ? 1.0F : 0.0F;
            this.oniWeight += (targetOni - this.oniWeight) * 0.14F;

            if (this.getIntimateTimer() > 0 && this.ticksExisted % 8 == 0) {
                spawnHeartParticles(3);
            }

            if (this.isSleepingInBed() && this.ticksExisted % 35 == 0) {
                spawnHeartParticles(1);
            }

            if (this.isOniMode() && this.rand.nextInt(4) == 0) {
                this.world.spawnParticle(
                    EnumParticleTypes.END_ROD,
                    this.posX + (this.rand.nextDouble() - 0.5D) * 0.8D,
                    this.posY + 1.2D + this.rand.nextDouble() * 0.7D,
                    this.posZ + (this.rand.nextDouble() - 0.5D) * 0.8D,
                    0.0D, 0.03D, 0.0D
                );
            }
        }
    }

    @Override
    public EnumActionResult applyPlayerInteraction(EntityPlayer player, Vec3d vec, EnumHand hand) {
        if (hand != EnumHand.MAIN_HAND) {
            return super.applyPlayerInteraction(player, vec, hand);
        }

        ItemStack held = player.getHeldItem(hand);

        if (!held.isEmpty() && isGiftItem(held)) {
            if (!this.world.isRemote) {
                this.ownerUUID = player.getUniqueID();
                if (!player.capabilities.isCreativeMode) {
                    held.shrink(1);
                }
                this.heal(8.0F);
                this.addAffection(10);
                this.setShyTimer(75);
                this.setShySide(this.rand.nextBoolean() ? 1 : -1);
                player.sendMessage(new TextComponentString("§b[Рем]§f Это для Рем?! Большое спасибо, я буду беречь это!"));
                this.world.setEntityState(this, (byte) 7);
            }
            return EnumActionResult.SUCCESS;
        }

        if (held.isEmpty()) {
            if (this.world.isRemote) {
                ReZeroMod.proxy.openRemGui(this);
            } else if (this.ownerUUID == null) {
                this.ownerUUID = player.getUniqueID();
            }
            return EnumActionResult.SUCCESS;
        }

        return super.applyPlayerInteraction(player, vec, hand);
    }

    public void performAction(EntityPlayer player, int action) {
        this.ownerUUID = player.getUniqueID();
        if (action == ACTION_PAT) {
            this.startHeadPat(player);
        } else if (action == ACTION_KISS) {
            this.startKiss(player);
        } else if (action == ACTION_INTIMATE) {
            this.startIntimate(player);
        }
    }

    private boolean isGiftItem(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.APPLE
            || item == Items.CAKE
            || item == Items.COOKIE
            || item == Item.getItemFromBlock(Blocks.RED_FLOWER)
            || item == Item.getItemFromBlock(Blocks.YELLOW_FLOWER);
    }

    private void moveCloserToPlayer(EntityPlayer player, double targetDist) {
        double dx = this.posX - player.posX;
        double dz = this.posZ - player.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist > targetDist && dist > 0.05D) {
            double nx = player.posX + (dx / dist) * targetDist;
            double nz = player.posZ + (dz / dist) * targetDist;
            this.setPosition(nx, this.posY, nz);
        }
    }

    private void startHeadPat(EntityPlayer player) {
        this.moveCloserToPlayer(player, 1.05D);
        this.faceEntity(player, 180.0F, 180.0F);
        this.getNavigator().clearPath();

        this.setKissTimer(0);
        this.setIntimateTimer(0);
        this.setPatTimer(38);
        this.setShyTimer(70);
        this.setShySide(this.rand.nextBoolean() ? 1 : -1);
        this.setLastAction(ACTION_PAT);
        this.recentActionTimer = 400;
        this.addAffection(5);

        String[] pool = (this.getAffection() >= 45) ? PAT_LINES_HIGH : PAT_LINES_LOW;
        player.sendMessage(new TextComponentString(pool[this.rand.nextInt(pool.length)]));
        this.world.setEntityState(this, (byte) 7);
    }

    private void startKiss(EntityPlayer player) {
        this.moveCloserToPlayer(player, 0.85D);
        this.faceEntity(player, 180.0F, 180.0F);
        this.getNavigator().clearPath();

        this.setPatTimer(0);
        this.setIntimateTimer(0);
        this.setKissTimer(34);
        this.setShyTimer(115);
        this.setShySide(this.rand.nextBoolean() ? 1 : -1);
        this.setLastAction(ACTION_KISS);
        this.recentActionTimer = 600;
        this.addAffection(12);

        player.sendMessage(new TextComponentString(KISS_LINES[this.rand.nextInt(KISS_LINES.length)]));
        this.world.setEntityState(this, (byte) 8);
    }

    private void startIntimate(EntityPlayer player) {
        this.setLocationAndAngles(player.posX, player.posY, player.posZ, player.rotationYaw + 180.0F, 0.0F);
        this.renderYawOffset = player.rotationYaw + 180.0F;
        this.rotationYawHead = player.rotationYaw + 180.0F;
        this.getNavigator().clearPath();

        this.setPatTimer(0);
        this.setKissTimer(0);
        this.setIntimateTimer(1);
        this.setShySide(this.rand.nextBoolean() ? 1 : -1);
        this.setLastAction(ACTION_INTIMATE);
        this.recentActionTimer = 800;
        this.addAffection(18);

        player.sendMessage(new TextComponentString(INTIMATE_LINES[this.rand.nextInt(INTIMATE_LINES.length)]));
        this.world.setEntityState(this, (byte) 10);
    }

    public void onOwnerSleep(EntityPlayer player, BlockPos bedPos) {
        this.ownerUUID = player.getUniqueID();
        this.getNavigator().clearPath();

        if (this.getAffection() < 50) {
            this.setGuardingBed(true);
            this.setSleepingInBed(false);
            this.faceEntity(player, 180.0F, 180.0F);
            player.sendMessage(new TextComponentString("§b[Рем]§f Спокойной ночи. Рем постоит рядом и поохраняет ваш сон."));
            return;
        }

        IBlockState state = this.world.getBlockState(bedPos);
        EnumFacing facing = EnumFacing.SOUTH;
        if (state.getBlock() instanceof BlockBed) {
            facing = state.getValue(BlockBed.FACING);
        }

        BlockPos secondBed = null;
        for (EnumFacing dir : EnumFacing.HORIZONTALS) {
            BlockPos check = bedPos.offset(dir);
            if (this.world.getBlockState(check).getBlock() instanceof BlockBed) {
                if (dir != facing && dir != facing.getOpposite()) {
                    secondBed = check;
                    break;
                }
            }
        }

        if (secondBed != null) {
            this.sleepX = secondBed.getX() + 0.5D;
            this.sleepY = secondBed.getY() + 0.56D;
            this.sleepZ = secondBed.getZ() + 0.5D;
        } else {
            EnumFacing side = facing.rotateY();
            this.sleepX = bedPos.getX() + 0.5D + side.getFrontOffsetX() * 0.42D;
            this.sleepY = bedPos.getY() + 0.56D;
            this.sleepZ = bedPos.getZ() + 0.5D + side.getFrontOffsetZ() * 0.42D;
        }

        this.sleepYaw = facing.getHorizontalAngle();
        this.setSleepingInBed(true);
        this.setGuardingBed(false);
        this.setPosition(this.sleepX, this.sleepY, this.sleepZ);

        player.sendMessage(new TextComponentString("§b[Рем]§f Можно Рем ляжет рядом?.. Спокойной ночи."));
    }

    public void onOwnerWakeUp(EntityPlayer player, boolean sleptThroughNight) {
        if (!this.isSleepingInBed() && !this.isGuardingBed()) return;

        boolean wasSleeping = this.isSleepingInBed();
        this.setSleepingInBed(false);
        this.setGuardingBed(false);

        if (sleptThroughNight) {
            this.addAffection(5);
            player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 2400, 0));
            player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 600, 0));

            if (this.rand.nextFloat() < 0.30F) {
                Item[] breakfast = { Items.COOKIE, Items.APPLE, Items.BREAD };
                ItemStack food = new ItemStack(breakfast[this.rand.nextInt(breakfast.length)], 1);
                if (!player.inventory.addItemStackToInventory(food)) {
                    player.dropItem(food, false);
                }
                player.sendMessage(new TextComponentString("§b[Рем]§f Доброе утро! Рем уже успела приготовить вам небольшой завтрак."));
            } else if (wasSleeping) {
                player.sendMessage(new TextComponentString("§b[Рем]§f Доброе утро! Рядом с вами Рем спалось так спокойно..."));
            } else {
                player.sendMessage(new TextComponentString("§b[Рем]§f Доброе утро! Ночь прошла спокойно, Рем присматривала за вами."));
            }
            this.world.setEntityState(this, (byte) 7);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        float damage = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        if (this.isOniMode()) {
            damage += 5.0F;
        }
        boolean hit = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
        if (hit) {
            double dx = entityIn.posX - this.posX;
            double dz = entityIn.posZ - this.posZ;
            double dist = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
            entityIn.addVelocity((dx / dist) * 0.65D, 0.35D, (dz / dist) * 0.65D);
            this.swingArm(EnumHand.MAIN_HAND);
        }
        return hit;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleStatusUpdate(byte id) {
        if (id == 7) {
            spawnHeartParticles(7);
        } else if (id == 8) {
            spawnHeartParticles(16);
        } else if (id == 10) {
            spawnHeartParticles(24);
        } else if (id == 11) {
            ClientEvents.triggerWhiteFlash(1000L);
            spawnHeartParticles(28);
        } else if (id == 9) {
            for (int i = 0; i < 14; i++) {
                this.world.spawnParticle(
                    EnumParticleTypes.END_ROD,
                    this.posX + (this.rand.nextDouble() - 0.5D) * 0.6D,
                    this.posY + 1.65D + (this.rand.nextDouble() - 0.5D) * 0.3D,
                    this.posZ + (this.rand.nextDouble() - 0.5D) * 0.6D,
                    (this.rand.nextDouble() - 0.5D) * 0.12D,
                    0.06D,
                    (this.rand.nextDouble() - 0.5D) * 0.12D
                );
            }
        } else {
            super.handleStatusUpdate(id);
        }
    }

    @SideOnly(Side.CLIENT)
    private void spawnHeartParticles(int count) {
        for (int i = 0; i < count; i++) {
            double dx = this.rand.nextGaussian() * 0.025D;
            double dy = this.rand.nextGaussian() * 0.025D + 0.05D;
            double dz = this.rand.nextGaussian() * 0.025D;
            this.world.spawnParticle(
                EnumParticleTypes.HEART,
                this.posX + (this.rand.nextFloat() * 0.9F - 0.45F),
                this.posY + 1.45D + (this.rand.nextFloat() * 0.55F),
                this.posZ + (this.rand.nextFloat() * 0.9F - 0.45F),
                dx, dy, dz
            );
        }
    }

    public void addMemory(String role, String content) {
        synchronized (this.chatMemory) {
            this.chatMemory.add(new String[]{role, content});
            while (this.chatMemory.size() > 6) {
                this.chatMemory.removeFirst();
            }
        }
    }

    public int getPatTimer() { return this.dataManager.get(PAT_TIMER); }
    public void setPatTimer(int v) { this.dataManager.set(PAT_TIMER, v); }

    public int getKissTimer() { return this.dataManager.get(KISS_TIMER); }
    public void setKissTimer(int v) { this.dataManager.set(KISS_TIMER, v); }

    public int getIntimateTimer() { return this.dataManager.get(INTIMATE_TIMER); }
    public void setIntimateTimer(int v) { this.dataManager.set(INTIMATE_TIMER, v); }

    public int getShyTimer() { return this.dataManager.get(SHY_TIMER); }
    public void setShyTimer(int v) { this.dataManager.set(SHY_TIMER, v); }

    public int getShySide() { return this.dataManager.get(SHY_SIDE); }
    public void setShySide(int v) { this.dataManager.set(SHY_SIDE, v); }

    public boolean isOniMode() { return this.dataManager.get(ONI_MODE); }
    public void setOniMode(boolean v) { this.dataManager.set(ONI_MODE, v); }

    public int getAffection() { return this.dataManager.get(AFFECTION); }
    public void addAffection(int delta) {
        int next = Math.max(0, Math.min(100, this.getAffection() + delta));
        this.dataManager.set(AFFECTION, next);
    }

    public int getLastAction() { return this.dataManager.get(LAST_ACTION); }
    public void setLastAction(int v) { this.dataManager.set(LAST_ACTION, v); }

    public boolean isSleepingInBed() { return this.dataManager.get(SLEEPING); }
    public void setSleepingInBed(boolean v) { this.dataManager.set(SLEEPING, v); }

    public boolean isGuardingBed() { return this.dataManager.get(GUARDING); }
    public void setGuardingBed(boolean v) { this.dataManager.set(GUARDING, v); }

    public float getSmoothPat(float pt) { return this.prevPatWeight + (this.patWeight - this.prevPatWeight) * pt; }
    public float getSmoothKiss(float pt) { return this.prevKissWeight + (this.kissWeight - this.prevKissWeight) * pt; }
    public float getSmoothIntimate(float pt) { return this.prevIntimateWeight + (this.intimateWeight - this.prevIntimateWeight) * pt; }
    public float getSmoothBlush(float pt) { return this.prevBlushLevel + (this.blushLevel - this.prevBlushLevel) * pt; }
    public float getSmoothShy(float pt) { return this.prevShyWeight + (this.shyWeight - this.prevShyWeight) * pt; }
    public float getSmoothOni(float pt) { return this.prevOniWeight + (this.oniWeight - this.prevOniWeight) * pt; }
    public float getSmoothSleep(float pt) { return this.prevSleepWeight + (this.sleepWeight - this.prevSleepWeight) * pt; }

    @Override
    public boolean canBePushed() {
        return this.getIntimateTimer() <= 0 && !this.isSleepingInBed() && super.canBePushed();
    }

    @Override
    protected void collideWithEntity(Entity entityIn) {
        if (this.getIntimateTimer() <= 0 && !this.isSleepingInBed()) {
            super.collideWithEntity(entityIn);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        if (this.ownerUUID != null) {
            compound.setString("OwnerUUID", this.ownerUUID.toString());
        }
        compound.setInteger("Affection", this.getAffection());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("OwnerUUID")) {
            try {
                this.ownerUUID = UUID.fromString(compound.getString("OwnerUUID"));
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (compound.hasKey("Affection")) {
            this.dataManager.set(AFFECTION, compound.getInteger("Affection"));
        }
    }

    private static class EntityAIDefendOwner extends EntityAITarget {
        private final EntityRem rem;
        private EntityLivingBase hostile;

        public EntityAIDefendOwner(EntityRem rem) {
            super(rem, false);
            this.rem = rem;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            EntityPlayer owner = this.rem.getOwnerPlayer();
            if (owner == null) return false;

            EntityLivingBase attacker = owner.getRevengeTarget();
            if (attacker != null && attacker.isEntityAlive() && attacker != this.rem) {
                this.hostile = attacker;
                return true;
            }

            EntityLivingBase ownerTarget = owner.getLastAttackedEntity();
            if (ownerTarget != null && ownerTarget.isEntityAlive() && ownerTarget != this.rem
                && (owner.ticksExisted - owner.getLastAttackedEntityTime()) < 60) {
                this.hostile = ownerTarget;
                return true;
            }

            List<EntityLivingBase> nearby = this.rem.world.getEntitiesWithinAABB(
                EntityLivingBase.class,
                owner.getEntityBoundingBox().grow(9.0D, 4.0D, 9.0D)
            );
            EntityLivingBase closest = null;
            double bestDist = Double.MAX_VALUE;
            for (EntityLivingBase entity : nearby) {
                if (entity instanceof IMob && entity.isEntityAlive()) {
                    double d = owner.getDistanceSq(entity);
                    if (d < bestDist) {
                        bestDist = d;
                        closest = entity;
                    }
                }
            }
            if (closest != null) {
                this.hostile = closest;
                return true;
            }
            return false;
        }

        @Override
        public void startExecuting() {
            this.taskOwner.setAttackTarget(this.hostile);
            super.startExecuting();
        }
    }
}
