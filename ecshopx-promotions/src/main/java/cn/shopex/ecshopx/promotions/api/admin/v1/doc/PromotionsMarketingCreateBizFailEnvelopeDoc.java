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
 * 仅 OpenAPI 文档；创建满减满折业务失败信封（HTTP 仍 200）：
 * BadRequestException / 单参 ResourceException → 类级 DINGO_422 → {"data":{message,status_code:422}}（无 code 键）。
 * 文案族：请求体不能为空；{key} 格式错误（8 个 JSON 键 + distributor_id）；use_bound 非法/请选择主分类/请选择标签/请选择品牌；
 * 8 必填文案；活动类型有误/活动规则条件类型有误；时间格式/结束≤开始；活动商品必填/存在赠品/活动店铺必填/编辑的活动不存在；
 * 分类型规则（金额/件数条件必须大于1、满X元Y折 X元必须依次递增、折扣必须在区间1%-100%、给予折扣必须依次递增、
 * 满X元减Y元 X必须大于Y、赠品不能为空、赠品金额不能低于加价购金额、金额必须大于0、件数必须大于0、请至少选择一个会员等级、
 * 请选择导航栏颜色、请上传活动背景图）；跨促销冲突（在相同时段内同一个商品只能参加一个活动（含 marketing_id 与商品名后缀）、
 * 只能有一个全场赠活动、相同时间内已经存在组合商品促销、相同时间内不能重复商品限购活动:{name}、相同时间内已经存在团购活动 / 相同时间内已经存在助力砍价活动 / 相同时间内已经存在{类型名} / 秒杀冲突「{前缀}{秒杀类型}:{活动名}」）；标签不存在或不可用（member_tag_ids）；
 * 商品不存在/加价购的主商品不能设置为加价购的加价商品/关联活动商品出错/赠品保存出错/活动创建失败。
 */
@Schema(name = "PromotionsMarketingCreateBizFailEnvelope", description = "参数/规则/冲突失败（HTTP 200，data.status_code=422）")
public class PromotionsMarketingCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsMarketingCreateBizFailDataDoc data;

	@Schema(name = "PromotionsMarketingCreateBizFailData")
	public static class PromotionsMarketingCreateBizFailDataDoc {

		@Schema(description = "错误文案（校验链见类 javadoc；含动态后缀）", example = "满X元减Y元，X必须大于Y！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}
