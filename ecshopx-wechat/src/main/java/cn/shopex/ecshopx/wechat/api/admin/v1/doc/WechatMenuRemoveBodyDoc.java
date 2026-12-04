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
 * 仅 OpenAPI 文档；删除菜单请求体（**@RequestBody List<Map>，JSON 数组**；null → 空列表=清空菜单树）。与添加菜单共用校验/同步：
 * 主菜单 name trim 必填（「主菜单名称必填」）且 UTF-8 ≤12 字节（「主菜单名称不超过4个汉字或12个字母」）；second_menu 键必须存在且为数组（「子菜单列表格式错误」）。
 * appid 空白 → **嵌入 400**「当前账号未绑定公众号或小程序，请先授权绑定」（校验后才检查）。
 * 副作用：Redis SET menuTree:{sha1(appid+companyId+menu_tree)} 全量树 + 微信 menu/create 全量重设（**空数组=删除全部菜单**）。
 */
@Schema(name = "WechatMenuRemoveBody")
public class WechatMenuRemoveBodyDoc {

	@Schema(description = "主菜单名称（trim 必填；UTF-8 ≤12 字节）", requiredMode = Schema.RequiredMode.REQUIRED, example = "主菜单")
	public String name;

	@Schema(description = "子菜单数组（**键必须存在**，可为 []；元素须对象）", requiredMode = Schema.RequiredMode.REQUIRED)
	public java.util.List<WechatMenuRemoveSecondDoc> second_menu;

	@Schema(description = "菜单类型（无子菜单时生效：1 素材/2 view/3 miniprogram/4 wxsys；null/0/其他 → 空对象按钮）", example = "2")
	public Object menu_type;

	@Schema(description = "素材类型（menu_type=1：text/news/image）", example = "text")
	public String news_type;

	@Schema(description = "内容（menu_type=1：text 文本 / news、image {media_id}）", example = "回复文本")
	public Object content;

	@Schema(description = "跳转 URL（menu_type=2/3）", example = "https://example.com")
	public String url;

	@Schema(description = "小程序 appid（menu_type=3；空白回退 app_id）", example = "wx1234567890abcdef")
	public String appid;

	@Schema(description = "小程序 appid 回退键", example = "wx1234567890abcdef")
	public String app_id;

	@Schema(description = "小程序页面路径（menu_type=3）", example = "pages/index/index")
	public String pagepath;

	@Schema(description = "微信系统事件类型（menu_type=4）", example = "pic_sysphoto")
	public String wxsys;
}
