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

/**
 * 仅 OpenAPI 文档；设置分销配置请求体（SettingController.setConfig:83，**仅 body**，query 不参与）。
 * 消费键证据 PopularizeSettingSaveService.setConfig:140-198（基线合并写 Redis）：
 * isOpenPopularize（truthy：Boolean true/1/"true" 忽略大小写 → 开启，缺失即关闭）；
 * limit_rebate/limit_time/goods/isOpenGuide/isOpenShop/isOpenRecharge（键存在且值非 null 才覆盖，否则保留基线）；
 * is_open_wechat（**键缺失恒重置 false**）；internalOpenIdentity/isOpenPromoterInformation/banner_img/shop_img/
 * share_title/share_des/applets_share_img/h5_share_img/custompage_template_id（键存在即覆盖，含 null）；
 * qrcode_bg_img/promoter_qrcode_bg_img（**缺失恒重置空串**）；commission_type（仅 money/point，其他归 money；
 * **=point 时积分双开关未全开 → 422「未打开积分设置不可设置积分返佣」**）；
 * change_promoter（非空 Map 才覆盖）；popularize_ratio（非空 Map：type 缺省 profit，
 * **profit 两级合计 >100 → 422；order_money >50 → 422**；两级 ratio 归一 double、name 固定 上级/上上级）；
 * recharge（非空 Map：profit 两级同上归一，无上限校验）。
 */
@Schema(name = "PopularizeConfigSetBody")
public class PopularizeConfigSetBodyDoc {

	@Schema(description = "分销总开关（truthy：true/1/\"true\" 忽略大小写；**缺失即关闭**）", example = "true")
	public Object isOpenPopularize;

	@Schema(description = "提现门槛（键存在且非 null 才覆盖）", example = "1")
	public Object limit_rebate;

	@Schema(description = "结算等待天数（同上）", example = "0")
	public Object limit_time;

	@Schema(description = "参与商品（同上；all/数组）", example = "all")
	public Object goods;

	@Schema(description = "导购开关（同上）", example = "false")
	public Object isOpenGuide;

	@Schema(description = "店铺开关（同上）", example = "false")
	public Object isOpenShop;

	@Schema(description = "充值返利开关（同上）", example = "false")
	public Object isOpenRecharge;

	@Schema(description = "微信通知开关（**键缺失恒重置 false**）", example = "false")
	public Object is_open_wechat;

	@Schema(description = "内部身份开关（键存在即覆盖，含 null）", example = "false")
	public Object internalOpenIdentity;

	@Schema(description = "推广员资料开关（同上）", example = "false")
	public Object isOpenPromoterInformation;

	@Schema(description = "分销 banner 图（同上）", example = "")
	public Object banner_img;

	@Schema(description = "店铺图（同上）", example = "")
	public Object shop_img;

	@Schema(description = "分享标题（同上）", example = "")
	public Object share_title;

	@Schema(description = "分享描述（同上）", example = "")
	public Object share_des;

	@Schema(description = "小程序分享图（同上）", example = "")
	public Object applets_share_img;

	@Schema(description = "H5 海报图（同上）", example = "")
	public Object h5_share_img;

	@Schema(description = "自定义页模板 ID（同上）", example = "0")
	public Object custompage_template_id;

	@Schema(description = "二维码背景图（**缺失恒重置空串**）", example = "")
	public Object qrcode_bg_img;

	@Schema(description = "推广员二维码背景图（**缺失恒重置空串**）", example = "")
	public Object promoter_qrcode_bg_img;

	@Schema(description = "佣金形式（仅 money/point，其他归 money；=point 时积分双开关未全开 → 嵌入 422「未打开积分设置不可设置积分返佣」）",
			allowableValues = {"money", "point"}, example = "money")
	public Object commission_type;

	@Schema(description = "更换上级设置（非空 Map 才覆盖：type + filter{no_threshold,vip_grade,consume_money,order_num}）",
			example = "{\"type\":\"no_threshold\",\"filter\":{\"no_threshold\":0,\"vip_grade\":\"vip\",\"consume_money\":0,\"order_num\":0}}")
	public Object change_promoter;

	@Schema(description = "分销比例（非空 Map；type 缺省 profit；**profit 两级合计 ≤100、order_money ≤50** 否则嵌入 422；"
			+ "两级 ratio 归一 double、name 固定 上级/上上级）",
			example = "{\"type\":\"profit\",\"profit\":{\"first_level\":{\"ratio\":10},\"second_level\":{\"ratio\":5}}}")
	public Object popularize_ratio;

	@Schema(description = "充值返利比例（非空 Map；profit 两级 ratio 归一，无上限校验）",
			example = "{\"profit\":{\"first_level\":{\"ratio\":10},\"second_level\":{\"ratio\":5}}}")
	public Object recharge;
}