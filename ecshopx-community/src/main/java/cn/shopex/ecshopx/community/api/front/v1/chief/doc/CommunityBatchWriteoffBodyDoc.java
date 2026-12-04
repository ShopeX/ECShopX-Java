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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；一键核销请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错）。
 * activity_id 必填（宽松解析：null/非数字 → 0 → 422 活动ID必填）。
 */
@Schema(name = "CommunityBatchWriteoffBody")
public class CommunityBatchWriteoffBodyDoc {

	@Schema(description = "活动 id（宽松解析 >0）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object activity_id;
}
