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
 * 仅 OpenAPI 文档；团长创建活动请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；否则仅 body；非法 JSON 不报错）。
 * activity_name 必填 ≤200 字符；start_time/end_time 必填（DateExpressionParser：epoch 数字/@epoch/关键词/日期格式；非法 → 嵌入 422 开始・结束时间格式错误，本类 DINGO_422）。
 * items 必填（数组〔元素 long 或 {item_id}〕或逗号串；去重后 >0；按 **default_item_id** 匹配本租户 items，数量不符/超 2000 → 422 商品参数错误）。
 * ziti 必填（标量 id/数字串 或 数组[{ziti_id,condition_num,remark}]；空 → 422 请选择自提点）。activity_pics/desc/intro 可选（空白落库 []/空串）；activity_status 缺省 public。
 * 团长无绑定店铺（distributor_id≤0）→ 422 当前团长没有配置店铺；商品店铺与团长店铺不一致 → 422 只能选择一个店铺的商品开团。
 */
@Schema(name = "CommunityCreateActivityBody")
public class CommunityCreateActivityBodyDoc {

	@Schema(description = "活动名称（必填；trim 后 ≤200 字符）", requiredMode = Schema.RequiredMode.REQUIRED, example = "周末水果团")
	public String activity_name;

	@Schema(description = "开始时间（必填；epoch 秒/@epoch/日期表达式）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1767225600")
	public Object start_time;

	@Schema(description = "结束时间（必填；同上格式）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1767830400")
	public Object end_time;

	@Schema(description = "商品（必填；id 数组/对象数组{item_id}/逗号串；按 default_item_id 匹配；≤2000 去重）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2]")
	public Object items;

	@Schema(description = "自提点（必填；标量 id 或 [{ziti_id,condition_num,remark}]）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"ziti_id\":1,\"condition_num\":0,\"remark\":\"\"}]")
	public Object ziti;

	@Schema(description = "活动图片（可选；空白落库 []）")
	public Object activity_pics;

	@Schema(description = "活动描述（可选；空白落库空串）")
	public Object activity_desc;

	@Schema(description = "活动简介（可选）")
	public Object activity_intro;

	@Schema(description = "活动状态（可选；缺省 public）", example = "public")
	public String activity_status;
}
