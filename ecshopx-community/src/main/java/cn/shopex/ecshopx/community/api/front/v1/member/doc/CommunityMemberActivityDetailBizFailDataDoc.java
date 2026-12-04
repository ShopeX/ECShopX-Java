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


package cn.shopex.ecshopx.community.api.front.v1.member.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员详情失败 data（嵌入 422）：活动ID无效（path 非正整数，**本类 DINGO_400 → BadRequest 嵌入 400**）/ 无效的活动（不存在/他租户，Resource 422）。
 */
@Schema(name = "CommunityMemberActivityDetailBizFailData")
public class CommunityMemberActivityDetailBizFailDataDoc {

	@Schema(description = "错误文案（两种固定）", example = "无效的活动")
	public String message;

	@Schema(description = "嵌入状态码（422 无效的活动；活动ID无效走 400 信封）", example = "422")
	public Integer status_code;
}
