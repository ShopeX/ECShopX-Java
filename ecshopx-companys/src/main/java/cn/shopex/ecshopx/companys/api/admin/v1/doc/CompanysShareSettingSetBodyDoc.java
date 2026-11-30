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
 * 仅 OpenAPI 文档；设置分享设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.setShareSetting}（query 首个非空白值 + body 覆盖）→
 * {@code buildShareSettingNestedWhitelist}（:3198-3225）：仅 6 场景键
 * index/planting/itemlist/group/seckill/coupon；场景值为对象时仅取内层
 * title/desc/imageUrl（存在的键，值原样透传不校验类型）；场景值非对象时改读平铺键
 * {@code scene.field}（18 个）；空内层不落库；其余键忽略。
 * country_code：String 原样 / 其他非 null 值 String.valueOf / null → null；
 * 写侧 resolveLang null/空白 → zh-CN，否则 trim（不校验 langue.list）。
 * 写入 {@code saveSingleLangWholeKeyReplace}：整键覆盖 shareSetting:{companyId}，
 * **仅存当前语言切片，其他语言切片丢失**；序列化/Redis 写异常吞掉仍返回成功。
 */
@Schema(
		name = "CompanysShareSettingSetBody",
		description = "设置分享设置请求体（6 场景嵌套对象或等价平铺键 scene.field 二选一，"
				+ "场景值非对象时才读平铺键；仅 title/desc/imageUrl 生效，其余键忽略；"
				+ "query 与 body 同名键 body 优先；整键覆盖写当前语言切片）")
public class CompanysShareSettingSetBodyDoc {

	@Schema(
			description = "语言标签（可选；String 原样，其他非 null 值 String.valueOf；"
					+ "null/空白回落 zh-CN，否则 trim 原样作存储根下键，不校验 langue.list）",
			example = "zh-CN")
	public Object country_code;

	@Schema(description = "首页分享（对象；仅内层 title/desc/imageUrl 生效，键可缺失；非对象时改读 index.* 平铺键）")
	public CompanysShareSettingSetSceneDoc index;

	@Schema(description = "种草分享（对象；同上；非对象时改读 planting.* 平铺键）")
	public CompanysShareSettingSetSceneDoc planting;

	@Schema(description = "商品列表分享（对象；同上；非对象时改读 itemlist.* 平铺键）")
	public CompanysShareSettingSetSceneDoc itemlist;

	@Schema(description = "拼团分享（对象；同上；非对象时改读 group.* 平铺键）")
	public CompanysShareSettingSetSceneDoc group;

	@Schema(description = "秒杀分享（对象；同上；非对象时改读 seckill.* 平铺键）")
	public CompanysShareSettingSetSceneDoc seckill;

	@Schema(description = "优惠券分享（对象；同上；非对象时改读 coupon.* 平铺键）")
	public CompanysShareSettingSetSceneDoc coupon;

	@Schema(name = "index.title", description = "平铺通道：首页分享标题（仅 index 键非对象时读取；值原样透传）")
	public Object index_title;

	@Schema(name = "index.desc", description = "平铺通道：首页分享描述（仅 index 键非对象时读取）")
	public Object index_desc;

	@Schema(name = "index.imageUrl", description = "平铺通道：首页分享图片 URL（仅 index 键非对象时读取）")
	public Object index_imageUrl;

	@Schema(name = "planting.title", description = "平铺通道：种草分享标题（仅 planting 键非对象时读取）")
	public Object planting_title;

	@Schema(name = "planting.desc", description = "平铺通道：种草分享描述（仅 planting 键非对象时读取）")
	public Object planting_desc;

	@Schema(name = "planting.imageUrl", description = "平铺通道：种草分享图片 URL（仅 planting 键非对象时读取）")
	public Object planting_imageUrl;

	@Schema(name = "itemlist.title", description = "平铺通道：商品列表分享标题（仅 itemlist 键非对象时读取）")
	public Object itemlist_title;

	@Schema(name = "itemlist.desc", description = "平铺通道：商品列表分享描述（仅 itemlist 键非对象时读取）")
	public Object itemlist_desc;

	@Schema(name = "itemlist.imageUrl", description = "平铺通道：商品列表分享图片 URL（仅 itemlist 键非对象时读取）")
	public Object itemlist_imageUrl;

	@Schema(name = "group.title", description = "平铺通道：拼团分享标题（仅 group 键非对象时读取）")
	public Object group_title;

	@Schema(name = "group.desc", description = "平铺通道：拼团分享描述（仅 group 键非对象时读取）")
	public Object group_desc;

	@Schema(name = "group.imageUrl", description = "平铺通道：拼团分享图片 URL（仅 group 键非对象时读取）")
	public Object group_imageUrl;

	@Schema(name = "seckill.title", description = "平铺通道：秒杀分享标题（仅 seckill 键非对象时读取）")
	public Object seckill_title;

	@Schema(name = "seckill.desc", description = "平铺通道：秒杀分享描述（仅 seckill 键非对象时读取）")
	public Object seckill_desc;

	@Schema(name = "seckill.imageUrl", description = "平铺通道：秒杀分享图片 URL（仅 seckill 键非对象时读取）")
	public Object seckill_imageUrl;

	@Schema(name = "coupon.title", description = "平铺通道：优惠券分享标题（仅 coupon 键非对象时读取）")
	public Object coupon_title;

	@Schema(name = "coupon.desc", description = "平铺通道：优惠券分享描述（仅 coupon 键非对象时读取）")
	public Object coupon_desc;

	@Schema(name = "coupon.imageUrl", description = "平铺通道：优惠券分享图片 URL（仅 coupon 键非对象时读取）")
	public Object coupon_imageUrl;

	@Schema(
			name = "CompanysShareSettingSetScene",
			description = "单场景分享配置（仅 title/desc/imageUrl 三键生效，均可选；值原样透传不校验类型；"
					+ "空内层不落库）")
	public static class CompanysShareSettingSetSceneDoc {

		@Schema(description = "分享标题（可选；值原样透传存储，通常为字符串）", example = "好物推荐")
		public Object title;

		@Schema(description = "分享描述（可选；值原样透传存储）", example = "分享描述")
		public Object desc;

		@Schema(description = "分享图片 URL（可选；值原样透传存储）", example = "https://example.com/share-index.png")
		public Object imageUrl;
	}
}