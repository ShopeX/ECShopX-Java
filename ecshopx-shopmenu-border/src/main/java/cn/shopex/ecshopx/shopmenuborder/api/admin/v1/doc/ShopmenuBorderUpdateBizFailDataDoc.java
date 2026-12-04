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
 * 仅 OpenAPI 文档；更新平台菜单业务/参数失败 data（HTTP 仍 200；控制器 catch → {data:{message,status_code}}）。
 */
@Schema(name = "ShopmenuBorderUpdateBizFailData")
public class ShopmenuBorderUpdateBizFailDataDoc {

	@Schema(description = "错误文案：缺少必填字段: shopmenu_id / 缺少必填字段: version（alias 非空白但未传 version）/ 无此菜单可更改 / 未查询到更新数据 / 已经相同的菜单唯一标识 / 子类菜单类型范围不能超过父类 / 子类菜单类型需在父类范围内（父子两向校验）/ menu_type 须为 JSON 字符串数组 / {sort,pid,version} 格式错误 / 未传菜单ID（嵌入码 400，控制器路径实际不可达）",
			example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码（异常嵌入码，未设置默认 422；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
