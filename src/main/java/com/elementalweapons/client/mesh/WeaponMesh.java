package com.elementalweapons.client.mesh;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * 매끄러운 무기 메쉬 (tools/weapons/mesh 에서 생성한 .wmsh).
 * 꼭짓점마다 위치·법선(부드러운 음영)·색(재질과 금속 반사를 미리 구운 색)·발광 여부.
 * 좌표는 아이템 모델 단위(px, 0~16 기준) → 그릴 때 /16.
 */
public final class WeaponMesh {
	final float[] pos, nrm;
	final int[] col;
	final boolean[] glow;
	final int[] idx;
	public final float minX, minY, minZ, maxX, maxY, maxZ;

	private WeaponMesh(float[] pos, float[] nrm, int[] col, boolean[] glow, int[] idx) {
		this.pos = pos; this.nrm = nrm; this.col = col; this.glow = glow; this.idx = idx;
		float a = 1e9F, b = 1e9F, c = 1e9F, d = -1e9F, e = -1e9F, f = -1e9F;
		for (int i = 0; i < pos.length; i += 3) {
			a = Math.min(a, pos[i]); b = Math.min(b, pos[i + 1]); c = Math.min(c, pos[i + 2]);
			d = Math.max(d, pos[i]); e = Math.max(e, pos[i + 1]); f = Math.max(f, pos[i + 2]);
		}
		minX = a; minY = b; minZ = c; maxX = d; maxY = e; maxZ = f;
	}

	public static WeaponMesh read(InputStream in) throws IOException {
		byte[] all = in.readAllBytes();
		ByteBuffer bb = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN);
		if (bb.getInt() != 0x48534D57) throw new IOException("not a wmsh");   // "WMSH"
		bb.getInt();   // version
		int nv = bb.getInt(), nt = bb.getInt();
		float[] pos = new float[nv * 3], nrm = new float[nv * 3];
		int[] col = new int[nv];
		boolean[] glow = new boolean[nv];
		for (int i = 0; i < nv; i++) {
			pos[i * 3] = bb.getShort() / 256F; pos[i * 3 + 1] = bb.getShort() / 256F; pos[i * 3 + 2] = bb.getShort() / 256F;   // 아이템 모델 기준(0~16) 그대로: 가운데 맞춤은 바닐라가 해 줌
			nrm[i * 3] = bb.get() / 127F; nrm[i * 3 + 1] = bb.get() / 127F; nrm[i * 3 + 2] = bb.get() / 127F;
			int fl = bb.get() & 0xFF;
			int r = bb.get() & 0xFF, g = bb.get() & 0xFF, b = bb.get() & 0xFF; bb.get();
			col[i] = 0xFF000000 | r << 16 | g << 8 | b;
			glow[i] = (fl & 1) != 0;
		}
		int[] idx = new int[nt * 3];
		for (int i = 0; i < idx.length; i++) idx[i] = bb.getShort() & 0xFFFF;
		for (int i = 0; i < pos.length; i++) pos[i] /= 16F;
		return new WeaponMesh(pos, nrm, col, glow, idx);
	}

	private static final int FULL_BRIGHT = 0xF000F0;

	/** 삼각형을 (마지막 꼭짓점을 겹친) 사각형으로 보냄 — 엔티티 렌더 타입은 사각형 단위 */
	public void render(PoseStack.Pose pose, VertexConsumer vc, int light, int overlay) {
		for (int t = 0; t < idx.length; t += 3) {
			for (int k = 0; k < 4; k++) {
				int v = idx[t + Math.min(k, 2)];
				int o = v * 3;
				vc.addVertex(pose, pos[o], pos[o + 1], pos[o + 2]).setColor(col[v]).setUv(0.5F, 0.5F).setOverlay(overlay)
						.setLight(glow[v] ? FULL_BRIGHT : light).setNormal(pose, nrm[o], nrm[o + 1], nrm[o + 2]);
			}
		}
	}
}
