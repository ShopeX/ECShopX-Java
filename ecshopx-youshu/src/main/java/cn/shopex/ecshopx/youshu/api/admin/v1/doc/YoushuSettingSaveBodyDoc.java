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


package cn.shopex.ecshopx.youshu.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；腾讯有数参数设置请求体（@FlexibleBody(required=false) Map；**任何 CT**：query/form 每键第一个值先入（**不 trim**），body **非 null 值**逐 key 覆盖（null 值不覆盖））。
 * id 决定分支：blank（null/false/数值 0（非 NaN）/空串・空白/"0"）→ **新增 insert**（重复调用会插入多行，查询取 LIMIT 1）；否则 → 更新（本租户无行 → 422「未查询到更新数据」；**id 值本身不参与定位**，恒改本租户 LIMIT 1 行）。
 * 9 个业务字段全部可选：非 null → toString+trim 落库；缺失/null → **空串覆盖原值**。api_url/sandbox_api_url 非空白时过 SSRF 守卫：仅 https://zhls.qq.com 或 https://test.zhls.qq.com（尾斜杠容忍；path/query/fragment/userinfo/端口外主机拒绝 → 422 固定文案；**原始输入落库，非归一化值**）。
 * **非法 JSON body 不产生真实 400**（required=false → null，仅剩 query/form）。
 */
@Schema(name = "YoushuSettingSaveBody")
public class YoushuSettingSaveBodyDoc {

	@Schema(description = "配置行 id（blank → 新增；非 blank → 更新本租户单行，值不参与定位）", example = "1")
	public Object id;

	@Schema(description = "有数 merchant_id（可选；缺失/null 落库空串）", example = "10001")
	public String merchant_id;

	@Schema(description = "有数 app_id 正式（可选；缺失/null 落库空串）", example = "youshu_app_id")
	public String app_id;

	@Schema(description = "有数 app_secret 正式（可选；缺失/null 落库空串）", example = "youshu_app_secret")
	public String app_secret;

	@Schema(description = "有数后端 api url 正式（可选；非空白仅允许 https://zhls.qq.com 或 https://test.zhls.qq.com，尾斜杠容忍）", example = "https://zhls.qq.com")
	public String api_url;

	@Schema(description = "有数 app_id 沙箱（可选；缺失/null 落库空串）", example = "sandbox_app_id")
	public String sandbox_app_id;

	@Schema(description = "有数 app_secret 沙箱（可选；缺失/null 落库空串）", example = "sandbox_app_secret")
	public String sandbox_app_secret;

	@Schema(description = "有数后端 api url 沙箱（可选；同 SSRF 守卫）", example = "https://test.zhls.qq.com")
	public String sandbox_api_url;

	@Schema(description = "小程序名称（可选；缺失/null 落库空串）", example = "示例小程序")
	public String weapp_name;

	@Schema(description = "小程序 app_id（可选；缺失/null 落库空串）", example = "wx1234567890abcdef")
	public String weapp_app_id;
}
