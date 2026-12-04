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
 * 仅 OpenAPI 文档；删除菜单参数失败 data（message + status_code，无 code 键；HTTP 仍 200）。未绑定分支嵌入 400，其余 422。
 */
@Schema(name = "WechatMenuRemoveBizFailData")
public class WechatMenuRemoveBizFailDataDoc {

	@Schema(description = "错误文案：主菜单名称必填 / 主菜单名称不超过4个汉字或12个字母 / 子菜单列表格式错误 / 子菜单名称必填 / 子菜单名称不超过8个汉字或16个字母（实际复查主菜单 name>24 字节）/ 子菜单内容必填 / 菜单类型参数错误 / 当前账号未绑定公众号或小程序，请先授权绑定（嵌入 400）", example = "主菜单名称必填")
	public String message;

	@Schema(description = "嵌入状态码（422 缺省；未绑定分支 400；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
