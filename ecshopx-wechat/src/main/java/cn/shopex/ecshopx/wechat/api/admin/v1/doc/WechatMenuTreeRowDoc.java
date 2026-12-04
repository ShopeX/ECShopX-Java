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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；菜单树行（Redis menuTree:{sha1(appid+companyId+menu_tree)} 存储行透传 + 归一化）。
 * menu_type **归一化为 int**（null/非法/空串→0；Boolean true→1）；second_menu **恒为数组**（缺失/非 List/空 → []；元素透传且 menu_type 同样归一化）。
 * 其余键为添加/删除菜单时写入的原样键（name/content/news_type/url/appid/pagepath/wxsys 等，见 WechatMenuRemoveBodyDoc）。
 */
@Schema(name = "WechatMenuTreeRow")
public class WechatMenuTreeRowDoc {

	@Schema(description = "主菜单名称", example = "主菜单")
	public String name;

	@Schema(description = "菜单类型（**归一化 int**：null/非法→0，true→1）", example = "1")
	public Integer menu_type;

	@Schema(description = "子菜单数组（**恒有**，缺失/空 → []；元素键透传 + menu_type 归一化）", example = "[]")
	public java.util.List<Object> second_menu;

	@Schema(description = "素材类型（menu_type=1 时写入：text/news/image）", example = "text")
	public String news_type;

	@Schema(description = "内容（写入原样：text 文本 / news、image {media_id}）", example = "回复文本")
	public Object content;

	@Schema(description = "跳转 URL（menu_type=2/3 写入）", example = "https://example.com")
	public String url;

	@Schema(description = "小程序 appid（menu_type=3 写入）", example = "wx1234567890abcdef")
	public String appid;

	@Schema(description = "小程序页面路径（menu_type=3 写入）", example = "pages/index/index")
	public String pagepath;

	@Schema(description = "微信系统事件类型（menu_type=4 写入）", example = "pic_sysphoto")
	public String wxsys;
}
