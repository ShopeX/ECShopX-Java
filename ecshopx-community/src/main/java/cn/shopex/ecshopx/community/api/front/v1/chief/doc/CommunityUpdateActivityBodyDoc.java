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
 * 仅 OpenAPI 文档；团长修改活动请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错）。
 * 必填同创建：activity_name ≤200 / start_time / end_time / items（default_item_id 匹配 ≤2000）/ ziti。**全量替换语义**：商品/自提点按差集增删（未列出的旧行删除）。
 * activity_intro **键存在才更新**（可置 null）；activity_status 非空白才更新（无枚举校验）；distributor_id 可选（提供时须等于活动现值，否则 422 不能修改活动绑定的店铺；空白/非数字 → 422 店铺ID格式错误）。
 * ziti 更新仅保留/新增关联（**不更新已有行 condition_num/remark**）。
 */
@Schema(name = "CommunityUpdateActivityBody")
public class CommunityUpdateActivityBodyDoc {

	@Schema(description = "活动名称（必填 ≤200）", requiredMode = Schema.RequiredMode.REQUIRED, example = "周末水果团")
	public String activity_name;

	@Schema(description = "开始时间（必填；epoch/@epoch/日期表达式）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1767225600")
	public Object start_time;

	@Schema(description = "结束时间（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1767830400")
	public Object end_time;

	@Schema(description = "商品（必填；全量替换差集增删）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2]")
	public Object items;

	@Schema(description = "自提点（必填；保留/新增/删除差集；已有行条件不更新）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"ziti_id\":1}]")
	public Object ziti;

	@Schema(description = "活动图片（可选；空白落库 []）")
	public Object activity_pics;

	@Schema(description = "活动描述（可选；空白落库空串）")
	public Object activity_desc;

	@Schema(description = "活动简介（**键存在才更新**；可 null）")
	public Object activity_intro;

	@Schema(description = "活动状态（可选；非空白才更新，无枚举校验）")
	public String activity_status;

	@Schema(description = "店铺 id（可选；须等于活动现值否则 422 不能修改活动绑定的店铺）", example = "10")
	public Object distributor_id;
}
