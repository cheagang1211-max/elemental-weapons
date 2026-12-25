package com.elementalweapons.client.mesh;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * 매끄러운 무기 메쉬 (tools/weapons/mesh 에서 생성한 .wmsh).
 * 꼭짓점마다 위치·법선(부드러운 음영)·색(재질과 금속 반사를 미리 구운 색)·발광 여부.
 * 좌표는 아이템 모델 단위(px, 0~16 기준) → 그릴 때 /16.
 * 모든 무기를 미리 읽어 두므로 파일과 같은 작은 정수형 그대로 보관 (그릴 때 실수로 바꿈).
 */
public final class WeaponMesh {
	private final short[] pos;
	private final byte[] nrm;
	private final int[] col;
	private final boolean[] glow;
	/** 네 개씩 사각형 하나 */
	private final char[] quads;
	public final float minX, minY, minZ, maxX, maxY, maxZ;

	/** 위치: 1/256 px, 16px = 1블록 (2의 거듭제곱이라 오차 없음) */
	private static final float POS = 1F / (256F * 16F);
	private static final float[] NRM = new float[256];
	static { for (int i = 0; i < 256; i++) NRM[i] = (byte) i / 127F; }

	private WeaponMesh(short[] pos, byte[] nrm, int[] col, boolean[] glow, char[] quads) {
		this.pos = pos; this.nrm = nrm; this.col = col; this.glow = glow; this.quads = quads;
		float a = 1e9F, b = 1e9F, c = 1e9F, d = -1e9F, e = -1e9F, f = -1e9F;
		for (int i = 0; i < pos.length; i += 3) {
			float x = pos[i] * POS, y = pos[i + 1] * POS, z = pos[i + 2] * POS;
			a = Math.min(a, x); b = Math.min(b, y); c = Math.min(c, z);
			d = Math.max(d, x); e = Math.max(e, y); f = Math.max(f, z);
		}
		minX = a; minY = b; minZ = c; maxX = d; maxY = e; maxZ = f;
	}

	public static WeaponMesh read(InputStream in) throws IOException {
		byte[] all = in.readAllBytes();
		ByteBuffer bb = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN);
		if (bb.getInt() != 0x48534D57) throw new IOException("not a wmsh");   // "WMSH"
		bb.getInt();   // version
		int nv = bb.getInt(), nt = bb.getInt();
		short[] pos = new short[nv * 3];
		byte[] nrm = new byte[nv * 3];
		int[] col = new int[nv];
		boolean[] glow = new boolean[nv];
		for (int i = 0; i < nv; i++) {
			pos[i * 3] = bb.getShort(); pos[i * 3 + 1] = bb.getShort(); pos[i * 3 + 2] = bb.getShort();   // 아이템 모델 기준(0~16) 그대로: 가운데 맞춤은 바닐라가 해 줌
			nrm[i * 3] = bb.get(); nrm[i * 3 + 1] = bb.get(); nrm[i * 3 + 2] = bb.get();
			int fl = bb.get() & 0xFF;
			int r = bb.get() & 0xFF, g = bb.get() & 0xFF, b = bb.get() & 0xFF; bb.get();
			col[i] = 0xFF000000 | r << 16 | g << 8 | b;
			glow[i] = (fl & 1) != 0;
		}
		char[] idx = new char[nt * 3];
		for (int i = 0; i < idx.length; i++) idx[i] = bb.getChar();
		return new WeaponMesh(pos, nrm, col, glow, toQuads(idx));
	}

	/**
	 * 엔티티 렌더 타입은 사각형 단위라, 삼각형을 하나씩 보내면 꼭짓점의 절반이 낭비됨.
	 * 변 하나를 같은 꼭짓점으로 맞댄 두 삼각형을 사각형으로 묶음: 사각형 (0,1,2,3)은 (0,1,2)·(2,3,0)으로 그려지므로 모양·색이 그대로임.
	 * 짝이 없는 삼각형은 마지막 꼭짓점을 겹친 사각형으로 둠.
	 */
	static char[] toQuads(char[] idx) {
		int nt = idx.length / 3;
		Map<Integer, Integer> edge = new HashMap<>(idx.length * 2);   // 방향 있는 변 → 삼각형 * 3 + 변 번호
		for (int i = 0; i < idx.length; i++) edge.putIfAbsent(idx[i] << 16 | idx[i / 3 * 3 + (i + 1) % 3], i);
		boolean[] used = new boolean[nt];
		char[] out = new char[nt * 4];
		int n = 0;
		for (int t = 0; t < nt; t++) {
			if (used[t]) continue;
			used[t] = true;
			char a = idx[t * 3], b = idx[t * 3 + 1], c = idx[t * 3 + 2], d = c;
			for (int k = 0; k < 3; k++) {
				char u = idx[t * 3 + k], v = idx[t * 3 + (k + 1) % 3];
				Integer o = edge.get(v << 16 | u);
				if (o == null || used[o / 3]) continue;
				used[o / 3] = true;
				a = v; b = idx[t * 3 + (k + 2) % 3]; c = u;
				d = idx[o / 3 * 3 + (o + 2) % 3];
				break;
			}
			out[n++] = a; out[n++] = b; out[n++] = c; out[n++] = d;
		}
		return Arrays.copyOf(out, n);
	}

	private static final int FULL_BRIGHT = 0xF000F0;

	public void render(PoseStack.Pose pose, VertexConsumer vc, int light, int overlay) {
		for (char v : quads) {
			int o = v * 3;
			vc.addVertex(pose, pos[o] * POS, pos[o + 1] * POS, pos[o + 2] * POS).setColor(col[v]).setUv(0.5F, 0.5F).setOverlay(overlay)
					.setLight(glow[v] ? FULL_BRIGHT : light).setNormal(pose, NRM[nrm[o] & 0xFF], NRM[nrm[o + 1] & 0xFF], NRM[nrm[o + 2] & 0xFF]);
		}
	}
}