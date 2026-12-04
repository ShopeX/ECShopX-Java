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
 * 仅 OpenAPI 文档；提现列表参数失败 data（BadRequest → **方法级 DINGO_422 → 嵌入 422**）：分页参数错误（page 缺失/非数字/<1）/ 每页最多查询50条数据（pageSize 缺失/非数字/<1/>50）。
 */
@Schema(name = "CommunityWithdrawalListParamFailData")
public class CommunityWithdrawalListParamFailDataDoc {

	@Schema(description = "错误文案（两种固定）", example = "每页最多查询50条数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200；方法级 DINGO_422）", example = "422")
	public Integer status_code;
}
