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
 * 仅 OpenAPI 文档；笔记详情 topics 展开元素（topic 表行，恒 4 键；按原逗号串顺序，仅本租户命中行）。
 */
@Schema(name = "WsugcPostDetailTopicRow")
public class WsugcPostDetailTopicRowDoc {

	@Schema(description = "话题 id", example = "1")
	public Long topic_id;

	@Schema(description = "话题名", example = "秋季穿搭")
	public String topic_name;

	@Schema(description = "状态", example = "1")
	public Object status;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Object created;
}
