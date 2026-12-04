package com.elementalweapons.client.boss;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** 범용 보스를 그릴 때 필요한 정보 */
public class BossRenderState extends LivingEntityRenderState {
	public int attackPose;
	public boolean floating;
	/** 가게 주인·현자: 머리 위 큰 이름표 */
	public boolean bigLabel;
	/** 부드러운 움직임 (Smooth에서 옮겨 담음) */
	public final float[] pose = {1, 0, 0, 0};
	public float actAge = 99;
	/** 동작 클립 값 (BossClips 채널) + 마지막 칸 = 공격 동작 세기 */
	public final float[] clip = new float[com.elementalweapons.client.anim.BossClips.SIZE];
	public int entityId;
	public float walkS, headYawS, headPitchS, turn, vy, flinch;
}
