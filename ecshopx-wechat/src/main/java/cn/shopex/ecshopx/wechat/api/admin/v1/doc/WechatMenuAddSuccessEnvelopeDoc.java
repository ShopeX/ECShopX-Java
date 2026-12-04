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
 * 仅 OpenAPI 文档；添加菜单成功信封（标准 ApiResult）。**data=校验后的入参原样回显**（List<Map>，键即请求体；schema 复用 WechatMenuRemoveBodyDoc）。
 * **与删除菜单差异：Redis 写失败/微信 create 失败被忽略，仍回显成功**（addMenuTree 丢弃 outcome）。
 * 副作用：Redis SET menuTree:{sha1(appid+companyId+menu_tree)} + 微信 menu/create 全量重设。
 * @Activated(routeAlias="wechat.add_menu")；POST 触发类级 @ShopLog；produces=application/json。
 */
@Schema(name = "WechatMenuAddSuccessEnvelope")
public class WechatMenuAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "入参原样回显（主菜单对象数组）")
	public java.util.List<WechatMenuRemoveBodyDoc> data;
}
