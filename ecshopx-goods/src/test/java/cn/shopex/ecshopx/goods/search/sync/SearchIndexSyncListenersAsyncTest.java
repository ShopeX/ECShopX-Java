/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.search.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionalEventListener;

class SearchIndexSyncListenersAsyncTest {

	@Test
	void onGoodsSearchDirtyIsAsyncAfterCommit() throws Exception {
		Method m = SearchIndexSyncListeners.class.getMethod("onGoodsSearchDirty", GoodsSearchDirtyEvent.class);
		Async async = m.getAnnotation(Async.class);
		assertNotNull(async);
		assertEquals("goodsSearchIndexSyncExecutor", async.value());
		assertNotNull(m.getAnnotation(TransactionalEventListener.class));
	}
}
