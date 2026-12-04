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
 * 仅 OpenAPI 文档；删除菜单（=全量重设）子菜单元素。name trim 必填（「子菜单名称必填」）；content 非空（字符串 trim/Map 非空，「子菜单内容必填」）。
 * 注意：子菜单长度校验实际复查**主菜单 name**（>24 字节才触发「子菜单名称不超过8个汉字或16个字母」，代码原样）。
 * 推送映射键：menu_type/news_type/content/url/appid（或 app_id）/pagepath/wxsys（同主菜单）。
 */
@Schema(name = "WechatMenuRemoveSecond")
public class WechatMenuRemoveSecondDoc {

	@Schema(description = "子菜单名称（trim 必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "子菜单A")
	public String name;

	@Schema(description = "子菜单内容（必填非空：text 文本 / news、image {media_id}）", requiredMode = Schema.RequiredMode.REQUIRED, example = "子菜单文本")
	public Object content;

	@Schema(description = "菜单类型（1 素材/2 view/3 miniprogram/4 wxsys；非数字 → 422「菜单类型参数错误」）", example = "1")
	public Object menu_type;

	@Schema(description = "素材类型（menu_type=1：text/news/image）", example = "text")
	public String news_type;

	@Schema(description = "跳转 URL（menu_type=2/3）", example = "https://example.com")
	public String url;

	@Schema(description = "小程序 appid（menu_type=3；空白回退 app_id）", example = "wx1234567890abcdef")
	public String appid;

	@Schema(description = "小程序 appid 回退键", example = "wx1234567890abcdef")
	public String app_id;

	@Schema(description = "小程序页面路径（menu_type=3）", example = "pages/index/index")
	public String pagepath;

	@Schema(description = "微信系统事件类型（menu_type=4，如 pic_sysphoto）", example = "pic_sysphoto")
	public String wxsys;
}
