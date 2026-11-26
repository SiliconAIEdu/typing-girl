import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { LESSONS, POOLS, CARDS } from '../src/content.js';

test('服务端可结算所有前端课程，卡包价格与可抽卡片一致', () => {
  const catalog = JSON.parse(readFileSync(new URL('../../typing-girl-service/typing-girl-server/src/main/resources/typing-catalog.json', import.meta.url)));
  assert.deepEqual(catalog.lessons, LESSONS.map(({ id, title, kind, ime, mode }) => ({ id, title, kind, ime: !!ime, story: mode === 'story' })));
  assert.deepEqual(catalog.pools, POOLS.map(({ tier, cost }) => ({ tier, cost, cards: CARDS.filter(card => card.tier === tier).map(card => card.id) })));
});
