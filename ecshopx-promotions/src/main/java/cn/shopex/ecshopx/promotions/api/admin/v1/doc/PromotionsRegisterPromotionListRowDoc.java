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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；注册促销列表行（toRowMap 8 键 + attachDistributorPromotionRelations 条件 distributor_id 包装，8-9 键）。
 * 仅 register_type=distributor 行；ad_pic/ad_title 多语言覆盖（applyAdPicAndTitle false 分支）。
 */
@Schema(name = "PromotionsRegisterPromotionListRow")
public class PromotionsRegisterPromotionListRowDoc {

	@Schema(description = "配置记录 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "是否开启（**字符串** \"true\"/\"false\"；null → \"\"）", example = "true")
	public String is_open;

	@Schema(description = "注册类型（general 普通/membercard 会员卡/distributor 分销商；null → \"\"）", example = "general")
	public String register_type;

	@Schema(description = "注册引导广告标题（null → \"\"；general/membercard 多语言非空覆盖）", example = "注册有礼")
	public String ad_title;

	@Schema(description = "注册引导图片 URL（null → \"\"；general/membercard 多语言非空覆盖）", example = "https://cdn.example.com/ad.jpg")
	public String ad_pic;

	@Schema(description = "赠送参数（DB JSON 解析：对象/数组原形；空/非法 → []；标量 → 字符串）", example = "{\"point\":10}")
	public Object promotions_value;

	@Schema(description = "注册引导跳转路径（DB JSON 解析：对象/数组原形；空/非法/标量 → []）", example = "[]")
	public Object register_jump_path;

	@Schema(description = "【条件键：存在 register 关联且分销商查有】关联分销商包装：ids=全部关联 ID（去重保序）；"
			+ "list=店铺 key/label 数组（**created DESC 固定前 100 条**，key=distributor_id、label=name 查无 \"\"）",
			example = "{\"ids\":[5,6],\"list\":[{\"key\":5,\"label\":\"旗舰店\"}]}")
	public Object distributor_id;
}
