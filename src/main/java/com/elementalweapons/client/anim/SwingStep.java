package com.elementalweapons.client.anim;

/** 렌더 상태에 붙이는 '몇 번째 콤보 휘두르기인지' (1·2·3) */
public interface SwingStep {
	int elementalweapons$step();
	void elementalweapons$setStep(int step);
	/** 부드러운 움직임: {앞으로 기울기, 옆 기울기, 플레이어면 1} */
	float[] elementalweapons$motion();
	/** 활 쏘기: BowPose.update 결과 */
	float[] elementalweapons$bow();
	/** 내 캐릭터인지 (히트스톱용) */
	boolean elementalweapons$local();
	/** 엔티티 id (검기 궤적용) */
	int elementalweapons$id();
	/** 플레이어 동작 클립 값 (PlayerClips 채널) + 마지막 칸 = 스킬 동작 세기 */
	float[] elementalweapons$clip();
	/** 전투 동작 값 (Motion 채널 + 세기·조준·두손 간격), 마지막 칸 = 플레이어면 1 */
	float[] elementalweapons$move();
}
