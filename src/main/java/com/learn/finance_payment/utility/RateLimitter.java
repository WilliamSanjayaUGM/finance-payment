package com.learn.finance_payment.utility;

import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.stereotype.Component;

@Component
public class RateLimitter {
	private final int capacity = 5;
	private final long timeWindow = 6000;
	
	private Map<UUID, Deque<Long>> map = new ConcurrentHashMap<>();
	
	public boolean allowRequest(UUID userId) {
		long now = System.currentTimeMillis();
		map.putIfAbsent(userId, new ConcurrentLinkedDeque<Long>());
		Deque<Long> queue = map.get(userId);
		
		while(!queue.isEmpty() && now - queue.peekFirst() >= timeWindow) {
			queue.pollFirst();
		}
		
		if(queue.size() >= capacity) {
			return false;
		}
		
		queue.addLast(now);
		return true;
	}
}
