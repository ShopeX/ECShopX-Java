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


package cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增平台菜单业务/参数失败 data（HTTP 仍 200；控制器 catch Resource/BadRequest → {data:{message,status_code}}）。
 */
@Schema(name = "ShopmenuBorderAddBizFailData")
public class ShopmenuBorderAddBizFailDataDoc {

	@Schema(description = "错误文案：菜单唯一标识不能为空 / 已经相同的菜单唯一标识 / 上级菜单不存在 / 功能菜单下不能有子菜单 / 子类菜单类型范围不能超过父类 / 子类菜单类型需在父类范围内 / 创建菜单失败（INSERT 影响非 1）/ menu_type 须为 JSON 字符串数组 / shopmenu_id 格式错误",
			example = "已经相同的菜单唯一标识")
	public String message;

	@Schema(description = "嵌入状态码（异常嵌入码，未设置默认 422；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
