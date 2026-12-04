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
 * 仅 OpenAPI 文档；新建图片标签请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；否则仅 body）。
 * tag_name：必填（null/trim 空白 → 422「tag名称不能为空」）；**同名查重全局不限租户（代码原样）**→ 422「同名标签已存在」。
 * user_id：仅 local profile 且 JWT operator_id 为 0 时兜底操作人（落库 user_id 恒 0）。
 * 恒置 user_id=0/p_order=0/source=2；operator_id/mobile/company_id 取 JWT（mobile 缺省字符串0、company_id 缺省 1）。
 * 副作用：INSERT tag + 操作日志（失败忽略）。**无 @Activated**。
 */
@Schema(name = "WsugcTagCreateBody")
public class WsugcTagCreateBodyDoc {

	@Schema(description = "标签名（必填；全局唯一）", requiredMode = Schema.RequiredMode.REQUIRED, example = "秋季新品")
	public Object tag_name;

	@Schema(description = "操作人 id 兜底（仅 local profile 且 JWT operator_id 为 0 时生效）", example = "1001")
	public Object user_id;
}
