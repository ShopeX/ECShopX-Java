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
 * 仅 OpenAPI 文档；修改活动状态失败 data（message + status_code 422；HTTP 仍 200；DINGO_422）。
 * 文案：活动ID无效（path 非正整数）/ 活动状态错误（空白或非 5 枚举）/ 无效的活动（不存在/他租户）/ 没有商品被购买，不能成团 / 未达最低成团金额，不能成团（condition_type=money）/ 未达起送量，不能成团（缺省 num）。
 */
@Schema(name = "CommunityActivityStatusBizFailData")
public class CommunityActivityStatusBizFailDataDoc {

	@Schema(description = "错误文案（六种固定）", example = "未达起送量，不能成团")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
