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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分享设置响应（**非 ApiResult：{"data":{...}}，无 code/msg**，
 * wechat front WxappController.getShareSetting → WxappShareSettingService.getFrontShareScene）。
 *
 * <p>数据源 **Redis shareSetting:{company_id}**，结构 {语言标签: {场景键: {title,desc,imageUrl}}}。
 * 取 country_code（缺省 zh-CN）语言切片下 **shareindex（缺省 index）** 场景对象。
 *
 * <p>**命中场景 → 该场景对象键原样透传**（保存端写 title/desc/imageUrl 三键）；
 * **键缺失/非法 JSON/语言切片缺失/场景不是对象 → 默认 {title:"",desc:"",imageUrl:""}**。
 *
 * <p>保存端场景键集合：index / planting / itemlist / group / seckill / coupon
 * （shareindex 可传其它值，未配置即回落默认三键）。
 *
 * <p>副作用：无（只读 Redis）。
 */
@Schema(
		name = "WechatFrontShareSettingBody",
		description = "分享设置响应（裸 {data}；命中场景对象透传，缺失回落三键空串）")
public class WechatFrontShareSettingBodyDoc {

	@Schema(description = "分享文案（title/desc/imageUrl；场景对象其它键透传）")
	public WechatFrontShareSettingDataDoc data;

	@Schema(name = "WechatFrontShareSettingData", description = "分享文案（默认三键；命中时按场景对象透传）")
	public static class WechatFrontShareSettingDataDoc {

		@Schema(description = "分享标题（缺失 → 空串）", example = "示例商城")
		public String title;

		@Schema(description = "分享描述（缺失 → 空串）", example = "精选好物")
		public String desc;

		@Schema(description = "分享图 URL（缺失 → 空串）", example = "https://cdn.example.com/share.png")
		public String imageUrl;
	}
}
