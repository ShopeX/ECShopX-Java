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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除报名活动请求体（**@FlexibleBody(required=false) Map，仅读取 activity_id 一个键**，其余键忽略）。
 * 取值优先级：Content-Type 含 application/json 且 body.activity_id 非 null → 用 body 值；
 * 否则扁平参数（query / form；含 activity_id[] 数组后缀与括号折叠）→ 再否则 request.getParameter("activity_id")。
 * **宽松假值不报错**：null/缺失/空串/"0"/数值 0/false/空数组（或首元素为假值）→ HTTP 200 成功但 data=[]（无操作）。
 * 字符串按 PHP intval 风格解析：前导空白+符号+连续数字前缀（如 "12abc"→12），无数字前缀→0→[]；超界饱和至 Long.MAX/MIN。
 * 数组取首元素递归；true→1。company_id 取 Operator JWT，不接受请求方传入。
 */
@Schema(name = "SelfserviceRegistrationActivityDeleteBody")
public class SelfserviceRegistrationActivityDeleteBodyDoc {

	@Schema(description = "报名活动ID（唯一读取键；非必填——缺失/宽松假值 → 200 data=[] 无操作；字符串 intval 前缀解析；数组取首元素；须属于当前公司，否则 422「无权访问该报名活动」）", example = "101")
	public Object activity_id;
}
