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
 * 仅 OpenAPI 文档；checkChief 业务失败 data（ResourceException → 嵌入 422）：未查询到更新数据（认领/名称同步 UPDATE 0 行或重载 null）/ 当前用户不是团长（distributor 行构建重查失败）。
 */
@Schema(name = "CommunityCheckChiefBizFailData")
public class CommunityCheckChiefBizFailDataDoc {

	@Schema(description = "错误文案（两种固定）", example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
