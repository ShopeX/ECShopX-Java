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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；笔记列表成功 data（**多态：无数据 → data=[]**；命中 → {list,total_count} 键排序，无 pager）。
 */
@Schema(name = "WsugcPostListData")
public class WsugcPostListDataDoc {

	@Schema(description = "笔记行数组（列表变换行，见 WsugcPostListRow）")
	public java.util.List<WsugcPostListRowDoc> list;

	@Schema(description = "过滤后总数", example = "1")
	public Long total_count;
}
