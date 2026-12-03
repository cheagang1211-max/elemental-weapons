package com.elementalweapons.client.anim;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** 동작 채널 이름표 (좌우 반전 규칙 포함) */
final class ChannelSet implements Clip.Channels {
	private final Map<String, Integer> idx = new HashMap<>();
	private final Set<String> neg;
	ChannelSet(String[] names, Set<String> neg) { for (int i = 0; i < names.length; i++) idx.put(names[i], i); this.neg = neg; }
	@Override public int index(String n) { Integer i = idx.get(n); return i == null ? -1 : i; }
	@Override public int count() { return idx.size(); }
	@Override public String mirror(String n) {
		if (n.length() == 2 && (n.charAt(0) == 'r' || n.charAt(0) == 'l') && idx.containsKey((n.charAt(0) == 'r' ? "l" : "r") + n.charAt(1)))
			return (n.charAt(0) == 'r' ? "l" : "r") + n.charAt(1);
		return n;
	}
	@Override public boolean negateOnMirror(String n) { return neg.contains(n); }
}
