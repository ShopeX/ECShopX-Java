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


package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；获取分销配置 data（PopularizeSettingSaveService.getConfig:118-138）。
 * 基线 = Redis popularize config JSON（缺失/解析失败 → buildDefaultConfig 21 键）
 * + popularize_ratio/recharge 嵌套缺省补全 + commission_type null→money + goods 归一
 * + isOpenPopularize（字符串）+ normalizeGoodsForApi + ensureChangePromoterForDisplay
 * + 单层化（distributor/merchant/pathSource）+ 图片平台缺省 + **is_open_point（Boolean 追加）** + internalOpenIdentity 布尔化
 * = **24 键上限**（存储可含额外键透传，不列契约）。恒对象。
 */
@Schema(name = "PopularizeConfigData", description = "分销配置（24 键上限）")
public class PopularizeConfigDataDoc {

	@Schema(description = "提现门槛（缺省 1；存储原样）", example = "1")
	public Object limit_rebate;

	@Schema(description = "结算等待天数（缺省 0）", example = "0")
	public Object limit_time;

	@Schema(description = "微信通知开关（缺省 false；存储原样）", example = "false")
	public Object is_open_wechat;

	@Schema(description = "导购开关（缺省 false）", example = "false")
	public Object isOpenGuide;

	@Schema(description = "店铺开关（缺省 false）", example = "false")
	public Object isOpenShop;

	@Schema(description = "充值返利开关（缺省 false）", example = "false")
	public Object isOpenRecharge;

	@Schema(description = "参与商品（缺省 \"all\"；null → all；空 Map → []；List 原样）", example = "all")
	public Object goods;

	@Schema(description = "分销 banner 图（缺失/null/空 → 平台缺省图配置）", example = "")
	public String banner_img;

	@Schema(description = "店铺图（缺省空串）", example = "")
	public String shop_img;

	@Schema(description = "二维码背景图（缺失/null → 平台缺省）", example = "")
	public String qrcode_bg_img;

	@Schema(description = "推广员二维码背景图（同缺省）", example = "")
	public String promoter_qrcode_bg_img;

	@Schema(description = "分享标题（缺省空串）", example = "")
	public String share_title;

	@Schema(description = "分享描述（缺省空串）", example = "")
	public String share_des;

	@Schema(description = "小程序分享图（缺失/null/空 → 平台缺省）", example = "")
	public String applets_share_img;

	@Schema(description = "H5 海报图（缺失/null → 平台缺省）", example = "")
	public String h5_share_img;

	@Schema(description = "内部身份开关（**getConfig 恒布尔化**：toString trim 严格 \"true\"）", example = "false")
	public Boolean internalOpenIdentity;

	@Schema(description = "推广员资料开关（缺省 false；存储原样）", example = "false")
	public Object isOpenPromoterInformation;

	@Schema(description = "自定义页模板 ID（缺省 0）", example = "0")
	public Object custompage_template_id;

	@Schema(description = "佣金形式（null → money；存储原样 money/point）", example = "money")
	public Object commission_type;

	@Schema(description = "更换上级设置（缺省 {type:no_threshold, filter:{no_threshold:0,vip_grade:vip,consume_money:0,order_num:0}}；ensureChangePromoterForDisplay 补全）", example = "{\"type\":\"no_threshold\",\"filter\":{\"no_threshold\":0,\"vip_grade\":\"vip\",\"consume_money\":0,\"order_num\":0}}")
	public Map<String, Object> change_promoter;

	@Schema(description = "分销比例（缺省 {type:profit, profit:{first_level:{ratio:0,name:上级},second_level:{ratio:0,name:上上级}}, order_money:同}；**distributor/merchant 会话或 pathSource=/sellers/popularize/popularizegoods → 单层化：first_level.name=业绩、移除 second_level**）", example = "{\"type\":\"profit\",\"profit\":{\"first_level\":{\"ratio\":0,\"name\":\"上级\"},\"second_level\":{\"ratio\":0,\"name\":\"上上级\"}},\"order_money\":{}}")
	public Map<String, Object> popularize_ratio;

	@Schema(description = "充值返利比例（缺省 {profit:{first_level/second_level 同 levelEntry}}；ensureRechargeProfitNestedDefaults 补全）", example = "{\"profit\":{}}")
	public Map<String, Object> recharge;

	@Schema(description = "分销总开关（**字符串 \"true\"/\"false\"**；Redis popularize is_open 严格 \"true\"）", example = "false")
	public String isOpenPopularize;

	@Schema(description = "积分双开关（**getConfig 恒追加**；isOpenMemberPoint 且 isOpenDeductPoint 均真）", example = "false")
	public Boolean is_open_point;

}
