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
 * 仅 OpenAPI 文档；团长修改活动状态请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错）。
 * activity_status 必填（空白 → 嵌入 422 活动状态错误〔BadRequest，本类 DINGO_422〕；非 5 枚举 → 同文案 422〔Resource〕）。
 */
@Schema(name = "CommunityActivityStatusBody")
public class CommunityActivityStatusBodyDoc {

	@Schema(description = "目标状态（private/public/protected/success/fail；success 触发成团条件校验）", requiredMode = Schema.RequiredMode.REQUIRED, example = "success")
	public String activity_status;
}
