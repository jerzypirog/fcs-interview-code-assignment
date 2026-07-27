# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**

From my experience I can say that there are different kinds of costs across warehouse and stores activities. Some of them may be directly allocated to the 
entity (like specific Warehouse) and some are shared between multiple or all entities. The main challenge with accurately tracking and allocating costs in 
fulfillment env is how those shared costs will be split between those entities.
I'd ask these questions:
1. How do we split the shared costs — and who decides the rule?
2. What happens when a warehouse manager disagrees with the costs assigned to them?
3. How do we handle changes over time? e.g. warehouses get replaced

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**

Step one is to make warehouses comparable. Scenario 1 would make visible warehouses and stores costs.
Second step would be to discuss different KPIs that would show how warehouses and stores operates:
- speed - how fast do we get orders to the customer/store? % of orders delivered without delay
- quality - do we get it right? Return rate, damage rate
Some stores/warehouses may operate better than others so visibility is very important. When we see data we can compare and try to understand what lays under 
  these numbers. 
Regarding optimization strategies we need to consider:
- cost of optimization (if it's cheap or almost free (like better schedules) then it would be easy win to implement it)
- risk of compromising service quality
- implementing optimization for pilot warehouse and comparing data


## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**

The main benefit is one version of the truth. Without the integration, finance and operations each have their own numbers for the same thing, and every 
meeting starts with arguing about which one is right.

I'd ask these questions:
1. Which financial systems do we need to talk to, and how can we get data from them — events, APIs, or only file exports?
2. What does "real-time" actually mean here? Same-day is usually enough for cost data; true real-time is expensive and rarely needed.
3. Who owns which data? Our tool owns the operational numbers, the financial system owns the actuals — the same field can't have two owners.
4. What happens when the numbers don't match? Failures and retries will happen, so we need a simple way to spot and fix differences.

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**

Fulfillment costs follow volume, and volume is seasonal. Hiring people, booking trucks and adding warehouse capacity all take time, so without a forecast 
every peak is handled last-minute and expensively. A budget also gives each warehouse manager a baseline to be measured against.

I'd ask these questions:
1. How often do we re-plan? An annual budget agreed in autumn is outdated by spring, so we probably need a rolling forecast (e.g. monthly) next to it.
2. How detailed should the budget be? Per warehouse and cost category is what a manager can act on — more detail than that just looks precise without being 
   accurate.
3. Where do demand forecasts come from today, and how good were they in the past?
4. Who owns the budget for each warehouse — operations or finance?
5. How do we handle special situations — peak season, or replacing a warehouse (the old site's history gives the new one its starting budget)?

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**

The old warehouse's cost history is the starting point for the new one. The replacement was decided for a reason — probably "the new site will do the same work cheaper" — and
without the old numbers there is nothing to check that promise against, so the new budget would be a guess. Reusing the business unit code (with the old warehouse archived,
not deleted) keeps the cost history of the area in one line. 

I'd ask these questions:
1. What exactly was promised when the replacement was approved, and can we measure it? e.g. "same volume, 15% cheaper per order" — that's the target the new site's budget comes from.
2. Do we keep one-off transition costs separate? Moving stock, training people and running both sites in parallel shouldn't land in the new warehouse's normal budget, or it looks over budget from day one.
3. How long does the new site get to reach its target costs? A new warehouse is slower and more expensive at the start — we should agree on the ramp-up period upfront and measure against it.
4. Are the two sites really comparable? If the new one is bigger or serves different stores, we should compare cost per order, not total cost.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
