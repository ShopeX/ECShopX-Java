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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取分享设置成功信封，对应
 * {@code ApiResult.ok(ShareSettingRedisService.getEffective(companyId, countryCode))}。
 * 证据：{@code ShareSettingRedisService.getEffective}（:75-87）= buildDefaultData（:134-144，
 * 恒 6 场景键 index/planting/itemlist/group/seckill/coupon，各 {title:"",desc:"",imageUrl:""}）
 * 再被语言切片**整键覆盖**（result.put，非逐字段合并）。
 * 语言切片：country_code null/空白 → zh-CN，否则 trim 原样作根下键（不校验 langue.list）；
 * 根/切片缺失/非对象/JSON 解析失败 → 空切片（仅缺省值）。
 * 写侧 {@code SettingController.buildShareSettingNestedWhitelist}（:3198-3225）仅写 6 场景 ×
 * {title,desc,imageUrl}，值原样透传不校验类型；遗留/外部写入可引入其余顶层键/内层键（extractLangSlice 全键透传）。
 * langue.list 未配置 → ResourceException（HTTP 200+422）；Redis 读取异常未捕获 → 500。
 */
@Schema(name = "CompanysShareSettingGetSuccessEnvelope")
public class CompanysShareSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分享设置（恒 6 场景键 + 语言切片整键覆盖，CompanysShareSettingGetData）")
	public CompanysShareSettingGetDataDoc data;

	@Schema(
			name = "CompanysShareSettingGetData",
			description = "恒 6 个场景键（固定顺序 index/planting/itemlist/group/seckill/coupon，缺省保证）；"
					+ "语言切片命中时对应场景**整键替换**为存储值（内层键可缺失）；"
					+ "遗留/外部写入可引入其余顶层键（切片全键透传，运行时决定）")
	public static class CompanysShareSettingGetDataDoc {

		@Schema(description = "首页分享（缺省 {title:\"\",desc:\"\",imageUrl:\"\"}；存储命中整键覆盖）")
		public CompanysShareSettingSceneDoc index;

		@Schema(description = "种草分享（缺省同上；存储命中整键覆盖）")
		public CompanysShareSettingSceneDoc planting;

		@Schema(description = "商品列表分享（缺省同上；存储命中整键覆盖）")
		public CompanysShareSettingSceneDoc itemlist;

		@Schema(description = "拼团分享（缺省同上；存储命中整键覆盖）")
		public CompanysShareSettingSceneDoc group;

		@Schema(description = "秒杀分享（缺省同上；存储命中整键覆盖）")
		public CompanysShareSettingSceneDoc seckill;

		@Schema(description = "优惠券分享（缺省同上；存储命中整键覆盖）")
		public CompanysShareSettingSceneDoc coupon;
	}

	@Schema(
			name = "CompanysShareSettingScene",
			description = "单场景分享配置（写侧白名单仅 title/desc/imageUrl 三键，键可缺失；"
					+ "值原样透传不校验类型，通常为字符串；遗留/外部写入可引入其余内层键）")
	public static class CompanysShareSettingSceneDoc {

		@Schema(description = "分享标题（透传，通常字符串；整场景缺省时为 \"\"）", example = "")
		public Object title;

		@Schema(description = "分享描述（透传，通常字符串；整场景缺省时为 \"\"）", example = "")
		public Object desc;

		@Schema(description = "分享图片 URL（透传，通常字符串；整场景缺省时为 \"\"）", example = "")
		public Object imageUrl;
	}
}